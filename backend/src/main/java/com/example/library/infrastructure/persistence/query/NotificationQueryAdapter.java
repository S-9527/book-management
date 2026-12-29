package com.example.library.infrastructure.persistence.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.application.dto.query.NotificationQuery;
import com.example.library.application.dto.view.NotificationView;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.port.query.NotificationQueryPort;
import com.example.library.domain.model.Notification;
import com.example.library.infrastructure.persistence.entity.NotificationPO;
import com.example.library.infrastructure.persistence.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationQueryAdapter implements NotificationQueryPort {

    private final NotificationMapper notificationMapper;

    @Override
    public PageView<NotificationView> search(NotificationQuery query) {
        int safePage = Math.max(query.page(), 1);
        int safeSize = Math.min(Math.max(query.size(), 1), 100);
        IPage<NotificationPO> result = notificationMapper.selectPage(new Page<>(safePage, safeSize),
                new LambdaQueryWrapper<NotificationPO>()
                        .eq(query.onlyUnread(), NotificationPO::getIsRead, false)
                        .orderByDesc(NotificationPO::getCreatedAt)
                        .orderByDesc(NotificationPO::getId));
        return new PageView<>(result.getRecords().stream()
                        .map(po -> NotificationView.from(Notification.reconstitute(po.getId(), po.getType(),
                                po.getTitle(), po.getContent(), po.getRefId(), po.getIsRead(), po.getCreatedAt())))
                        .toList(),
                result.getTotal(), (int) result.getPages(), safePage, safeSize);
    }

    @Override
    public long countUnread() {
        return notificationMapper.selectCount(new LambdaQueryWrapper<NotificationPO>()
                .eq(NotificationPO::getIsRead, false));
    }
}
