package com.example.library.domain.repository;

import com.example.library.domain.model.Notification;

import java.util.List;
import java.util.Optional;

/**
 * 通知聚合仓储。
 */
public interface NotificationRepository {

    Optional<Notification> findById(Long id);

    List<Notification> findAllUnread();

    Notification save(Notification notification);
}
