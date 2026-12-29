package com.example.library.application.dto.view;

import lombok.Data;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationView {

    private Long id;
    private String type;
    private String title;
    private String content;
    private Long refId;
    private boolean read;
    private Instant createdAt;

    public static NotificationView from(com.example.library.domain.model.Notification n) {
        return new NotificationView(n.getId(), n.getType().name(), n.getTitle(), n.getContent(),
                n.getRefId(), !n.isUnread(), n.getCreatedAt());
    }
}
