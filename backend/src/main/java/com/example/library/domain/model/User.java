package com.example.library.domain.model;

import com.example.library.domain.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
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
}
