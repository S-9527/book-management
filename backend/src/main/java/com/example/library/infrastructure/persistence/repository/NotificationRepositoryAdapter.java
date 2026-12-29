package com.example.library.infrastructure.persistence.repository;

import com.example.library.domain.model.Notification;
import com.example.library.domain.repository.NotificationRepository;
import com.example.library.infrastructure.persistence.entity.NotificationPO;
import com.example.library.infrastructure.persistence.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class NotificationRepositoryAdapter implements NotificationRepository {

    private final NotificationMapper notificationMapper;

    @Override
    public Optional<Notification> findById(Long id) {
        return Optional.ofNullable(notificationMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public List<Notification> findAllUnread() {
        return notificationMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<NotificationPO>()
                        .eq(NotificationPO::getIsRead, false))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Notification save(Notification notification) {
        NotificationPO po = toPO(notification);
        if (notification.getId() == null) {
            notificationMapper.insert(po);
        } else {
            notificationMapper.updateById(po);
        }
        return toDomain(notificationMapper.selectById(po.getId()));
    }

    private Notification toDomain(NotificationPO po) {
        return Notification.reconstitute(po.getId(), po.getType(), po.getTitle(), po.getContent(),
                po.getRefId(), po.getIsRead(), po.getCreatedAt());
    }

    private NotificationPO toPO(Notification notification) {
        NotificationPO po = new NotificationPO();
        po.setId(notification.getId());
        po.setType(notification.getType());
        po.setTitle(notification.getTitle());
        po.setContent(notification.getContent());
        po.setRefId(notification.getRefId());
        po.setIsRead(notification.getIsRead());
        po.setCreatedAt(notification.getCreatedAt());
        return po;
    }
}
