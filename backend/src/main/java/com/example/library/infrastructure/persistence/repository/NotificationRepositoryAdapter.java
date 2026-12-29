package com.example.library.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.domain.model.Notification;
import com.example.library.domain.model.PageResult;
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
    public PageResult<Notification> search(boolean onlyUnread, int page, int size) {
        IPage<NotificationPO> result = notificationMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<NotificationPO>()
                        .eq(onlyUnread, NotificationPO::getIsRead, false)
                        .orderByDesc(NotificationPO::getCreatedAt)
                        .orderByDesc(NotificationPO::getId));
        return PageResult.of(result.getRecords().stream().map(this::toDomain).toList(),
                result.getTotal(), (int) result.getPages(), page, size);
    }

    @Override
    public long countUnread() {
        return notificationMapper.selectCount(new LambdaQueryWrapper<NotificationPO>()
                .eq(NotificationPO::getIsRead, false));
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return Optional.ofNullable(notificationMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public List<Notification> findAllUnread() {
        return notificationMapper.selectList(new LambdaQueryWrapper<NotificationPO>()
                        .eq(NotificationPO::getIsRead, false))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Notification save(Notification notification) {
        NotificationPO po = toPO(notification);
        notificationMapper.insert(po);
        return findById(po.getId()).orElseThrow();
    }

    @Override
    public void update(Notification notification) {
        notificationMapper.updateById(toPO(notification));
    }

    private Notification toDomain(NotificationPO po) {
        return new Notification(po.getId(), po.getType(), po.getTitle(), po.getContent(),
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
