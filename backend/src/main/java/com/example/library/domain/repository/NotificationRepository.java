package com.example.library.domain.repository;

import com.example.library.domain.model.Notification;
import com.example.library.domain.model.PageResult;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository {

    PageResult<Notification> search(boolean onlyUnread, int page, int size);

    long countUnread();

    Optional<Notification> findById(Long id);

    List<Notification> findAllUnread();

    Notification save(Notification notification);

    void update(Notification notification);
}
