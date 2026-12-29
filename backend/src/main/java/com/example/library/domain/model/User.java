package com.example.library.domain.model;

import com.example.library.domain.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Setter(lombok.AccessLevel.PRIVATE)
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class User {

    private Long id;
    private String username;
    private String passwordHash;
    private String nickname;
    private Role role;
    private Boolean status;
    private Instant createdAt;

    public boolean isActive() {
        return Boolean.TRUE.equals(status);
    }

    public void ensureCanLogin(boolean passwordMatches) {
        if (!passwordMatches) {
            throw new DomainException(401, "用户名或密码错误");
        }
        if (!isActive()) {
            throw new DomainException(403, "账号已被禁用");
        }
    }

    public static User reconstitute(Long id, String username, String passwordHash, String nickname, Role role, Boolean status, java.time.Instant createdAt) {
        User o = new User();
        o.id = id;
        o.username = username;
        o.passwordHash = passwordHash;
        o.nickname = nickname;
        o.role = role;
        o.status = status;
        o.createdAt = createdAt;
        return o;
    }
}
