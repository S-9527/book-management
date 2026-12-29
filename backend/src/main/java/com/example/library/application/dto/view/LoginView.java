package com.example.library.application.dto.view;

import lombok.Data;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginView {

    private String token;
    private UserView user;
}
