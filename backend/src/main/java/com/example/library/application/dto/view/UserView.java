package com.example.library.application.dto.view;

import com.example.library.domain.model.User;
import lombok.Data;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserView {

    private Long id;
    private String username;
    private String nickname;
    private String role;

    public static UserView from(User user) {
        UserView view = new UserView();
        view.setId(user.getId());
        view.setUsername(user.getUsername());
        view.setNickname(user.getNickname());
        view.setRole(user.getRole().name());
        return view;
    }
}
