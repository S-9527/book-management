package com.example.library.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Setter(lombok.AccessLevel.PRIVATE)
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class Notification {

    private Long id;
    private NotificationType type;
    private String title;
    private String content;
    private Long refId;
    private Boolean isRead;
    private Instant createdAt;

    public static Notification create(NotificationType type, String title, String content, Long refId) {
        Notification notification = new Notification();
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRefId(refId);
        notification.setIsRead(false);
        return notification;
    }

    public void markRead() {
        this.isRead = true;
    }

    public boolean isUnread() {
        return !Boolean.TRUE.equals(isRead);
    }

    public static Notification reconstitute(Long id, NotificationType type, String title, String content, Long refId, Boolean isRead, java.time.Instant createdAt) {
        Notification o = new Notification();
        o.id = id;
        o.type = type;
        o.title = title;
        o.content = content;
        o.refId = refId;
        o.isRead = isRead;
        o.createdAt = createdAt;
        return o;
    }
}
