package com.shalash.escore.notification;

import com.google.firebase.messaging.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class FCMService {

    private Logger logger = LoggerFactory.getLogger(FCMService.class);

    // In-memory scheduler for delayed FCM sends (pool size configurable)
    private final ScheduledThreadPoolExecutor fcmScheduler;

    public FCMService(@org.springframework.beans.factory.annotation.Value("${fcm.scheduler.poolSize:4}") int poolSize) {
        ThreadFactory threadFactory = new ThreadFactory() {
            private final AtomicInteger counter = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "fcm-scheduler-" + counter.getAndIncrement());
                t.setDaemon(true);
                return t;
            }
        };
        this.fcmScheduler = new ScheduledThreadPoolExecutor(Math.max(1, poolSize), threadFactory);
        this.fcmScheduler.setRemoveOnCancelPolicy(true);
        logger.info("Initialized FCM scheduler with pool size {}", this.fcmScheduler.getCorePoolSize());
    }

    @jakarta.annotation.PreDestroy
    public void shutdownScheduler() {
        logger.info("Shutting down FCM scheduler");
        fcmScheduler.shutdown();
        try {
            if (!fcmScheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                logger.warn("FCM scheduler did not terminate in time, forcing shutdown now");
                fcmScheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fcmScheduler.shutdownNow();
        }
    }

    public void sendMessageToToken(NotificationRequest request) throws InterruptedException, ExecutionException {
        String messageId = ensureMessageId(request);
        Message message = getPreconfiguredMessageToToken(request);
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String jsonOutput = gson.toJson(message);
        String response = sendAndGetResponse(message);
        logger.info(
            "Sent message to token. messageId: " +
            messageId +
            ", Device token: " +
            request.getToken() +
            ", " +
            response +
            " msg " +
            jsonOutput
        );
    }

    private String sendAndGetResponse(Message message) throws InterruptedException, ExecutionException {
        return FirebaseMessaging.getInstance().sendAsync(message).get();
    }

    public void subscribeClientToTopic(ClientSubscriptionRequest request) throws InterruptedException, ExecutionException {
        if (
            request == null ||
            request.getToken() == null ||
            request.getToken().isBlank() ||
            request.getTopic() == null ||
            request.getTopic().isBlank()
        ) {
            throw new IllegalArgumentException("Token and topic must be provided");
        }
        var response = FirebaseMessaging.getInstance()
            .subscribeToTopicAsync(Collections.singletonList(request.getToken()), request.getTopic())
            .get();
        logger.info(
            "Subscribed token to topic. Token: " +
            request.getToken() +
            ", Topic: " +
            request.getTopic() +
            ", Success count: " +
            response.getSuccessCount() +
            ", Failure count: " +
            response.getFailureCount()
        );
    }

    public void unsubscribeClientFromTopic(ClientSubscriptionRequest request) throws InterruptedException, ExecutionException {
        if (
            request == null ||
            request.getToken() == null ||
            request.getToken().isBlank() ||
            request.getTopic() == null ||
            request.getTopic().isBlank()
        ) {
            throw new IllegalArgumentException("Token and topic must be provided");
        }
        var response = FirebaseMessaging.getInstance()
            .unsubscribeFromTopicAsync(Collections.singletonList(request.getToken()), request.getTopic())
            .get();
        logger.info(
            "Unsubscribed token from topic. Token: " +
            request.getToken() +
            ", Topic: " +
            request.getTopic() +
            ", Success count: " +
            response.getSuccessCount() +
            ", Failure count: " +
            response.getFailureCount()
        );
    }

    // Android-specific notification tuning
    private AndroidConfig getAndroidConfig(String topic) {
        return AndroidConfig.builder()
            .setTtl(Duration.ofMinutes(2).toMillis())
            .setCollapseKey(topic)
            .setPriority(AndroidConfig.Priority.HIGH)
            .setNotification(
                AndroidNotification.builder()
                    .setTag(topic)
                    // Play default notification sound on Android
                    .setSound("default")
                    .build()
            )
            .build();
    }

    // iOS (APNs) specific notification tuning
    private ApnsConfig getApnsConfig(String topic) {
        return ApnsConfig.builder()
            // High priority for alerting notifications on iOS
            .putHeader("apns-priority", "10")
            // Optionally indicate an alert push type (recommended by Apple for iOS 13+)
            .putHeader("apns-push-type", "alert")
            .setAps(
                Aps.builder()
                    .setCategory(topic)
                    .setThreadId(topic)
                    // Play default notification sound on iOS
                    .setSound("default")
                    .build()
            )
            .build();
    }

    private Message getPreconfiguredMessageToToken(NotificationRequest request) {
        return getPreconfiguredMessageBuilder(request).setToken(request.getToken()).build();
    }

    private String ensureMessageId(NotificationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("NotificationRequest must be provided");
        }
        String id = request.getMessageId();
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
            request.setMessageId(id);
        }
        return id;
    }

    private Message.Builder getPreconfiguredMessageBuilder(NotificationRequest request) {
        return getPreconfiguredMessageBuilder(request, request.getTopic());
    }

    private Message.Builder getPreconfiguredMessageBuilder(NotificationRequest request, String topicForConfig) {
        String messageId = ensureMessageId(request);
        AndroidConfig androidConfig = getAndroidConfig(topicForConfig);
        ApnsConfig apnsConfig = getApnsConfig(topicForConfig);
        Notification notification = Notification.builder().setTitle(request.getTitle()).setBody(request.getBody()).build();
        return Message.builder()
            .setApnsConfig(apnsConfig)
            .setAndroidConfig(androidConfig)
            .setNotification(notification)
            // Include a stable message id so clients can deduplicate across batches
            .putData("message_id", messageId);
    }

    public void sendMessageToAnyOfTopics(NotificationRequest request, List<String> topics) throws InterruptedException, ExecutionException {
        if (request == null) {
            throw new IllegalArgumentException("NotificationRequest must be provided");
        }
        if (topics == null || topics.isEmpty()) {
            throw new IllegalArgumentException("At least one topic must be provided");
        }
        // Ensure a stable message id for this whole multi-topic operation
        String messageId = ensureMessageId(request);
        List<String> cleaned = topics
            .stream()
            .filter(t -> t != null && !t.isBlank())
            .map(String::trim)
            .distinct()
            .collect(Collectors.toList());
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("At least one non-blank topic must be provided");
        }
        // If more than 5 topics are provided, split into batches of up to 5 (FCM condition limit)
        if (cleaned.size() <= 5) {
            Message message;
            String condition = null;
            if (cleaned.size() == 1) {
                // For a single topic, use setTopic for clarity and better delivery semantics
                String topic = cleaned.get(0);
                message = getPreconfiguredMessageBuilder(request, topic).setTopic(topic).build();
            } else {
                condition = cleaned.stream().map(t -> "'" + t + "' in topics").collect(Collectors.joining(" || "));
                message = getPreconfiguredMessageBuilder(request, "multi-topic").setCondition(condition).build();
            }

            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String jsonOutput = gson.toJson(message);
            String response = sendAndGetResponse(message);
            if (condition == null) {
                logger.info(
                    "Sent message to topic. messageId: {} | Topic: {} | {} msg {}",
                    messageId,
                    cleaned.get(0),
                    response,
                    jsonOutput
                );
            } else {
                logger.info(
                    "Sent message to topics condition. messageId: {} | Topics: {} | condition: {} | {} msg {}",
                    messageId,
                    cleaned,
                    condition,
                    response,
                    jsonOutput
                );
            }
        } else {
            // Batch sending: split into chunks of max 5 topics each, using OR (||) conditions per batch
            int batchSize = 5;
            int total = cleaned.size();
            int batches = (int) Math.ceil((double) total / batchSize);
            for (int i = 0; i < total; i += batchSize) {
                List<String> batch = cleaned.subList(i, Math.min(i + batchSize, total));
                Message message;
                String condition = null;
                if (batch.size() == 1) {
                    String topic = batch.get(0);
                    message = getPreconfiguredMessageBuilder(request, topic).setTopic(topic).build();
                } else {
                    condition = batch.stream().map(t -> "'" + t + "' in topics").collect(Collectors.joining(" || "));
                    message = getPreconfiguredMessageBuilder(request, "multi-topic").setCondition(condition).build();
                }
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                String jsonOutput = gson.toJson(message);
                String response = sendAndGetResponse(message);
                if (condition == null) {
                    logger.info(
                        "Sent batch {}/{} to single topic. messageId: {} | Topic: {} | {} msg {}",
                        (i / batchSize) + 1,
                        batches,
                        messageId,
                        batch.get(0),
                        response,
                        jsonOutput
                    );
                } else {
                    logger.info(
                        "Sent batch {}/{} to topics condition. messageId: {} | BatchTopics: {} | condition: {} | {} msg {}",
                        (i / batchSize) + 1,
                        batches,
                        messageId,
                        batch,
                        condition,
                        response,
                        jsonOutput
                    );
                }
            }
            logger.info(
                "Completed sending to all {} topics in {} batches (OR conditions per batch). messageId: {}",
                total,
                batches,
                messageId
            );
        }
    }

    // Schedules a notification to a specific device token at the given ZonedDateTime
    public void scheduleMessageToTokenAt(NotificationRequest request, ZonedDateTime when) {
        if (request == null) {
            throw new IllegalArgumentException("NotificationRequest must be provided");
        }
        if (when == null) {
            throw new IllegalArgumentException("ZonedDateTime must be provided");
        }
        long delayMs = Duration.between(Instant.now(), when.toInstant()).toMillis();
        if (delayMs <= 0) {
            // If time is in the past or now, send immediately
            try {
                sendMessageToToken(request);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("Interrupted while sending immediate FCM message", e);
            } catch (ExecutionException e) {
                logger.error("Failed to send immediate FCM message", e);
            }
            return;
        }
        fcmScheduler.schedule(
            () -> {
                try {
                    sendMessageToToken(request);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.error("Interrupted while sending scheduled FCM message", e);
                } catch (ExecutionException e) {
                    logger.error("Failed to send scheduled FCM message", e);
                }
            },
            delayMs,
            TimeUnit.MILLISECONDS
        );
        logger.info("Scheduled FCM message to token {} at {} (in {} ms)", request.getToken(), when, delayMs);
    }

    // Schedules a notification to any of the provided topics at the given ZonedDateTime
    public void scheduleMessageToAnyOfTopicsAt(NotificationRequest request, List<String> topics, ZonedDateTime when) {
        if (request == null) {
            throw new IllegalArgumentException("NotificationRequest must be provided");
        }
        if (topics == null || topics.isEmpty()) {
            throw new IllegalArgumentException("At least one topic must be provided");
        }
        if (when == null) {
            throw new IllegalArgumentException("ZonedDateTime must be provided");
        }
        long delayMs = Duration.between(Instant.now(), when.toInstant()).toMillis();
        Runnable task = () -> {
            try {
                sendMessageToAnyOfTopics(request, topics);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("Interrupted while sending scheduled FCM topic message", e);
            } catch (ExecutionException e) {
                logger.error("Failed to send scheduled FCM topic message", e);
            }
        };
        if (delayMs <= 0) {
            task.run();
            return;
        }
        fcmScheduler.schedule(task, delayMs, TimeUnit.MILLISECONDS);
        logger.info("Scheduled FCM message to topics {} at {} (in {} ms)", topics, when, delayMs);
    }
}
