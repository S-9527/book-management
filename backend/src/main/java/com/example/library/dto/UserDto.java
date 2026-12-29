package com.example.library.dto;

import com.example.library.entity.User;

public record UserDto(Long id, String username, String nickname, String role) {

    public static UserDto from(User user) {
        return new UserDto(user.getId(), user.getUsername(), user.getNickname(), user.getRole().name());
    }
}
