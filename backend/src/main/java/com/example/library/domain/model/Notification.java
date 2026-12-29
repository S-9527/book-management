package com.example.library.domain.model;

import com.example.library.domain.event.LibraryEvent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    private Long id;
    private NotificationType type;
    private String title;
    private String content;
    private Long refId;
    private Boolean isRead;
    private Instant createdAt;

    public static Notification fromEvent(LibraryEvent event) {
        Notification notification = new Notification();
        notification.setType(event.getType());
        notification.setTitle(event.getTitle());
        notification.setContent(event.getContent());
        notification.setRefId(event.getRefId());
        notification.setIsRead(false);
        return notification;
    }

    public void markRead() {
        this.isRead = true;
    }

    public boolean isUnread() {
        return !Boolean.TRUE.equals(isRead);
    }
}
