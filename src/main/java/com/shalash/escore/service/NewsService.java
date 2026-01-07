package com.shalash.escore.service;

import com.shalash.escore.domain.News;
import com.shalash.escore.domain.enumeration.FavoriteType;
import com.shalash.escore.domain.enumeration.NewsStatus;
import com.shalash.escore.notification.FCMService;
import com.shalash.escore.notification.NotificationRequest;
import com.shalash.escore.repository.NewsRepository;
import com.shalash.escore.service.dto.*;
import com.shalash.escore.service.mapper.NewsMapper;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.shalash.escore.domain.News}.
 */
@Service
@Slf4j
@Transactional
public class NewsService {

    private static final Logger LOG = LoggerFactory.getLogger(NewsService.class);

    private final NewsRepository newsRepository;

    private final NewsMapper newsMapper;

    private final FCMService fcmService;

    public NewsService(NewsRepository newsRepository, NewsMapper newsMapper, FCMService fcmService) {
        this.newsRepository = newsRepository;
        this.newsMapper = newsMapper;
        this.fcmService = fcmService;
    }

    /**
     * Save a news.
     *
     * @param newsDTO the entity to save.
     * @return the persisted entity.
     */
    public NewsDTO save(NewsDTO newsDTO) {
        LOG.debug("Request to save News : {}", newsDTO);
        // Preserve future publish date if status is SCHEDULED; otherwise normalize to now
        if (
            newsDTO.getPublishDate() != null &&
            newsDTO.getPublishDate().isAfter(ZonedDateTime.now()) &&
            newsDTO.getStatus() != NewsStatus.SCHEDULED
        ) {
            LOG.warn(
                "Publish date {} is in the future and status is {} ; normalizing to now.",
                newsDTO.getPublishDate(),
                newsDTO.getStatus()
            );
            newsDTO.setPublishDate(ZonedDateTime.now());
        }
        News news = newsMapper.toEntity(newsDTO);
        news = newsRepository.save(news);
        // For new entities, trigger notification/scheduling based on status
        try {
            notifyOnPublishTransition(newsDTO, news, null);
        } catch (Exception e) {
            log.error("Error while sending News notification on save : {}", newsDTO, e);
        }
        try {
            scheduleOnScheduledTransition(newsDTO, news, null);
        } catch (Exception e) {
            log.error("Error while scheduling News notification on save : {}", newsDTO, e);
        }
        return newsMapper.toDto(news);
    }

    /**
     * Update a news.
     *
     * @param newsDTO the entity to save.
     * @return the persisted entity.
     */
    public NewsDTO update(NewsDTO newsDTO) {
        LOG.debug("Request to update News : {}", newsDTO);
        // Fetch previous status before updating
        NewsStatus previousStatus = null;
        try {
            if (newsDTO.getId() != null) {
                previousStatus = newsRepository.findById(newsDTO.getId()).map(News::getStatus).orElse(null);
            }
        } catch (Exception e) {
            LOG.warn("Unable to fetch previous News status for id={}", newsDTO.getId(), e);
        }

        News news = newsMapper.toEntity(newsDTO);
        news = newsRepository.save(news);

        try {
            notifyOnPublishTransition(newsDTO, news, previousStatus);
        } catch (Exception e) {
            log.error("Error while processing News notification : {}", newsDTO, e);
        }
        try {
            scheduleOnScheduledTransition(newsDTO, news, previousStatus);
        } catch (Exception e) {
            log.error("Error while scheduling News notification : {}", newsDTO, e);
        }
        return newsMapper.toDto(news);
    }

    /**
     * Partially update a news.
     *
     * @param newsDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<NewsDTO> partialUpdate(NewsDTO newsDTO) {
        LOG.debug("Request to partially update News : {}", newsDTO);

        return newsRepository
            .findById(newsDTO.getId())
            .map(existingNews -> {
                newsMapper.partialUpdate(existingNews, newsDTO);

                return existingNews;
            })
            .map(newsRepository::save)
            .map(newsMapper::toDto);
    }

    /**
     * Get all the news with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<NewsDTO> findAllWithEagerRelationships(Pageable pageable) {
        return newsRepository.findAllWithEagerRelationships(pageable).map(newsMapper::toDto);
    }

    /**
     * Get one news by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<NewsDTO> findOne(Long id) {
        LOG.debug("Request to get News : {}", id);
        return newsRepository.findOneWithEagerRelationships(id).map(newsMapper::toDto);
    }

    /**
     * Delete the news by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete News : {}", id);
        newsRepository.deleteById(id);
    }

    private void notifyOnPublishTransition(NewsDTO newsDTO, News news, NewsStatus previousStatus) {
        // Notify when creating directly as PUBLISHED or transitioning from DRAFT/SCHEDULED to PUBLISHED
        NewsStatus newStatus = newsDTO.getStatus();
        boolean isCreatePublished = previousStatus == null && newStatus == NewsStatus.PUBLISHED;
        boolean transitionedToPublished =
            isCreatePublished ||
            (previousStatus != null &&
                (previousStatus == NewsStatus.DRAFT || previousStatus == NewsStatus.SCHEDULED) &&
                newStatus == NewsStatus.PUBLISHED);

        if (!transitionedToPublished) {
            LOG.debug(
                "Skipping notification for News id={} due to status transition. previousStatus={}, newStatus={}",
                newsDTO.getId(),
                previousStatus,
                newStatus
            );
            return;
        }

        if (!Boolean.TRUE.equals(newsDTO.getNotify())) {
            LOG.debug("Skipping notification for News id={} because notify flag is false/null", newsDTO.getId());
            return;
        }

        if (newsDTO.getPublishDate() != null && newsDTO.getPublishDate().isAfter(ZonedDateTime.now())) {
            LOG.debug(
                "Skipping notification for News id={} because publishDate is in the future: {}",
                newsDTO.getId(),
                newsDTO.getPublishDate()
            );
            return;
        }

        List<String> topics = buildUniqueTopics(newsDTO);

        if (!topics.isEmpty()) {
            NotificationRequest notificationRequest = NotificationRequest.builder().title(news.getTitle()).body(news.getContent()).build();
            try {
                fcmService.sendMessageToAnyOfTopics(notificationRequest, topics);
                LOG.info("Notification sent successfully for News id={} to topics {}", news.getId(), topics);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                LOG.error("Notification sending interrupted for News id={}", news.getId(), ie);
            } catch (java.util.concurrent.ExecutionException ee) {
                LOG.error("Notification sending failed for News id={}", news.getId(), ee);
            } catch (Exception e) {
                LOG.error("Unexpected error while sending notification for News id={}", news.getId(), e);
            }
        } else {
            LOG.debug("No topics to notify for News id={} - all associations are null/empty or have null IDs", news.getId());
        }
    }

    private List<String> buildUniqueTopics(NewsDTO newsDTO) {
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        if (newsDTO == null) {
            return new ArrayList<>();
        }
        if (newsDTO.getGames() != null) {
            newsDTO
                .getGames()
                .stream()
                .filter(Objects::nonNull)
                .map(GameDTO::getId)
                .filter(Objects::nonNull)
                .map(id -> FavoriteType.GAME + "_" + id)
                .forEach(unique::add);
        }
        if (newsDTO.getPlayers() != null) {
            newsDTO
                .getPlayers()
                .stream()
                .filter(Objects::nonNull)
                .map(PlayerDTO::getId)
                .filter(Objects::nonNull)
                .map(id -> FavoriteType.PLAYER + "_" + id)
                .forEach(unique::add);
        }
        if (newsDTO.getTeams() != null) {
            newsDTO
                .getTeams()
                .stream()
                .filter(Objects::nonNull)
                .map(TeamDTO::getId)
                .filter(Objects::nonNull)
                .map(id -> FavoriteType.TEAM + "_" + id)
                .forEach(unique::add);
        }
        if (newsDTO.getTournaments() != null) {
            newsDTO
                .getTournaments()
                .stream()
                .filter(Objects::nonNull)
                .map(TournamentDTO::getId)
                .filter(Objects::nonNull)
                .map(id -> FavoriteType.TOURNAMENT + "_" + id)
                .forEach(unique::add);
        }
        return new ArrayList<>(unique);
    }

    private void scheduleOnScheduledTransition(NewsDTO newsDTO, News news, NewsStatus previousStatus) {
        // Only schedule when status transitions to SCHEDULED from a different state
        NewsStatus newStatus = newsDTO.getStatus();
        boolean transitionedToScheduled =
            newStatus == NewsStatus.SCHEDULED && (previousStatus == null || previousStatus != NewsStatus.SCHEDULED);

        if (!transitionedToScheduled) {
            LOG.debug(
                "Skipping scheduling for News id={} due to status transition. previousStatus={}, newStatus={}",
                newsDTO.getId(),
                previousStatus,
                newStatus
            );
            return;
        }

        if (!Boolean.TRUE.equals(newsDTO.getNotify())) {
            LOG.debug("Skipping scheduling for News id={} because notify flag is false/null", newsDTO.getId());
            return;
        }

        if (newsDTO.getPublishDate() == null) {
            LOG.debug("Skipping scheduling for News id={} because publishDate is null", newsDTO.getId());
            return;
        }

        List<String> topics = buildUniqueTopics(newsDTO);

        if (topics.isEmpty()) {
            LOG.debug("No topics to schedule for News id={} - all associations are null/empty or have null IDs", news.getId());
            return;
        }

        NotificationRequest notificationRequest = NotificationRequest.builder().title(news.getTitle()).body(news.getContent()).build();
        try {
            fcmService.scheduleMessageToAnyOfTopicsAt(notificationRequest, topics, newsDTO.getPublishDate());
            LOG.info("Scheduled notification for News id={} at {} to topics {}", news.getId(), newsDTO.getPublishDate(), topics);
        } catch (Exception e) {
            LOG.error("Failed to schedule notification for News id={}", news.getId(), e);
        }
    }
}
