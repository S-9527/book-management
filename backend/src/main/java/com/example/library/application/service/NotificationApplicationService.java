package com.example.library.application.service;

import com.example.library.application.dto.query.NotificationQuery;
import com.example.library.application.dto.view.NotificationView;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.event.NotificationMessageFactory;
import com.example.library.domain.event.BookBorrowed;
import com.example.library.domain.event.BookOverdue;
import com.example.library.domain.event.BookReturned;
import com.example.library.application.port.query.NotificationQueryPort;
import com.example.library.domain.exception.NotFoundException;
import com.example.library.domain.model.Notification;
import com.example.library.domain.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationApplicationService {

    private final NotificationRepository notificationRepository;
    private final NotificationQueryPort notificationQueryPort;

    public PageView<NotificationView> page(NotificationQuery query) {
        return notificationQueryPort.search(query);
    }

    public long unreadCount() {
        return notificationQueryPort.countUnread();
    }

    public void markRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("通知不存在"));
        if (notification.isUnread()) {
            notification.markRead();
            notificationRepository.save(notification);
        }
    }

    public void markAllRead() {
        List<Notification> unread = notificationRepository.findAllUnread();
        for (Notification notification : unread) {
            notification.markRead();
            notificationRepository.save(notification);
        }
    }

    public void saveFromEvent(Object event) {
        Notification notification = switch (event) {
            case BookBorrowed e -> NotificationMessageFactory.from(e);
            case BookReturned e -> NotificationMessageFactory.from(e);
            case BookOverdue e -> NotificationMessageFactory.from(e);
            default -> throw new IllegalArgumentException("Unsupported event: " + event.getClass().getName());
        };
        notificationRepository.save(notification);
    }
}
