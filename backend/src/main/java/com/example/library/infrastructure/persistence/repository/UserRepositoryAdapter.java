package com.example.library.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library.domain.model.User;
import com.example.library.domain.repository.UserRepository;
import com.example.library.infrastructure.persistence.entity.UserPO;
import com.example.library.infrastructure.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final UserMapper userMapper;

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(userMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        UserPO po = userMapper.selectOne(new LambdaQueryWrapper<UserPO>().eq(UserPO::getUsername, username));
        return Optional.ofNullable(po).map(this::toDomain);
    }

    private User toDomain(UserPO po) {
        return User.reconstitute(po.getId(), po.getUsername(), po.getPasswordHash(), po.getNickname(),
                po.getRole(), po.getStatus(), po.getCreatedAt());
    }
}
