package com.example.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.common.NotFoundException;
import com.example.library.dto.NotificationDto;
import com.example.library.dto.PageResponse;
import com.example.library.entity.Notification;
import com.example.library.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationMapper notificationMapper;

    public PageResponse<NotificationDto> page(boolean onlyUnread, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        IPage<Notification> result = notificationMapper.selectPage(new Page<>(safePage, safeSize),
                new LambdaQueryWrapper<Notification>()
                        .eq(onlyUnread, Notification::getIsRead, false)
                        .orderByDesc(Notification::getCreatedAt)
                        .orderByDesc(Notification::getId));
        List<NotificationDto> content = result.getRecords().stream().map(this::toDto).toList();
        return PageResponse.of(content, result.getTotal(), (int) result.getPages(), safePage, safeSize);
    }

    public long unreadCount() {
        return notificationMapper.selectCount(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getIsRead, false));
    }

    public void markRead(Long id) {
        Notification notification = notificationMapper.selectById(id);
        if (notification == null) {
            throw new NotFoundException("通知不存在");
        }
        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notificationMapper.updateById(notification);
        }
    }

    public void markAllRead() {
        List<Notification> unread = notificationMapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getIsRead, false));
        for (Notification notification : unread) {
            notification.setIsRead(true);
            notificationMapper.updateById(notification);
        }
    }

    private NotificationDto toDto(Notification notification) {
        return new NotificationDto(
                notification.getId(),
                notification.getType().name(),
                notification.getTitle(),
                notification.getContent(),
                notification.getRefId(),
                Boolean.TRUE.equals(notification.getIsRead()),
                notification.getCreatedAt()
        );
    }
}
