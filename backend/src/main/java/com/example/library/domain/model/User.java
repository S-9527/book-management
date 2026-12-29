package com.example.library.domain.model;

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
}
