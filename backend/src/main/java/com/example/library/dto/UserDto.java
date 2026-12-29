package com.example.library.dto;

import com.example.library.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    private Long id;
    private String username;
    private String nickname;
    private String role;

    public static UserDto from(User user) {
        return new UserDto(user.getId(), user.getUsername(), user.getNickname(), user.getRole().name());
    }
}
