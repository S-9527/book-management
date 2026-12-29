package com.example.library.interfaces.rest;

import com.example.library.application.dto.command.LoginCommand;
import com.example.library.application.dto.view.LoginView;
import com.example.library.application.dto.view.UserView;
import com.example.library.application.service.AuthApplicationService;
import com.example.library.interfaces.rest.dto.ApiResponse;
import com.example.library.interfaces.rest.dto.LoginRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthApplicationService authService;

    @PostMapping("/login")
    public ApiResponse<LoginView> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(new LoginCommand(request.getUsername(), request.getPassword())));
    }

    @GetMapping("/me")
    public ApiResponse<UserView> me(Authentication authentication) {
        return ApiResponse.ok(authService.currentUser(authentication.getName()));
    }
}
