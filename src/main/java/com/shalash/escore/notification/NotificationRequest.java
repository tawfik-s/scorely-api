package com.shalash.escore.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class NotificationRequest {

    private String title;
    private String body;
    private String topic;
    private String token;
    // Unique identifier for the message so clients can deduplicate across batches
    private String messageId;
}
