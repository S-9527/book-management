package com.example.library.application.service;

import com.example.library.application.dto.query.NotificationQuery;
import com.example.library.application.dto.view.NotificationView;
import com.example.library.application.dto.view.PageView;
import com.example.library.domain.event.LibraryEvent;
import com.example.library.domain.exception.NotFoundException;
import com.example.library.domain.model.Notification;
import com.example.library.domain.model.PageResult;
import com.example.library.domain.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationApplicationService {

    private final NotificationRepository notificationRepository;

    public PageView<NotificationView> page(NotificationQuery query) {
        int safePage = Math.max(query.page(), 1);
        int safeSize = Math.min(Math.max(query.size(), 1), 100);
        PageResult<Notification> result = notificationRepository.search(query.onlyUnread(), safePage, safeSize);
        return new PageView<>(result.getContent().stream().map(this::toView).toList(),
                result.getTotalElements(), result.getTotalPages(), safePage, safeSize);
    }

    public long unreadCount() {
        return notificationRepository.countUnread();
    }

    public void markRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("通知不存在"));
        if (notification.isUnread()) {
            notification.markRead();
            notificationRepository.update(notification);
        }
    }

    public void markAllRead() {
        List<Notification> unread = notificationRepository.findAllUnread();
        for (Notification notification : unread) {
            notification.markRead();
            notificationRepository.update(notification);
        }
    }

    public void saveFromEvent(LibraryEvent event) {
        notificationRepository.save(Notification.fromEvent(event));
    }

    private NotificationView toView(Notification notification) {
        return new NotificationView(
                notification.getId(),
                notification.getType().name(),
                notification.getTitle(),
                notification.getContent(),
                notification.getRefId(),
                !notification.isUnread(),
                notification.getCreatedAt()
        );
    }
}
