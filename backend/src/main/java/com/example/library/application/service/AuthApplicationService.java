package com.example.library.application.service;

import com.example.library.application.dto.command.LoginCommand;
import com.example.library.application.dto.view.LoginView;
import com.example.library.application.dto.view.UserView;
import com.example.library.application.port.PasswordVerifier;
import com.example.library.application.port.TokenIssuer;
import com.example.library.domain.model.User;
import com.example.library.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthApplicationService {

    private final UserRepository userRepository;
    private final PasswordVerifier passwordVerifier;
    private final TokenIssuer tokenIssuer;

    public LoginView login(LoginCommand command) {
        User user = userRepository.findByUsername(command.username().trim())
                .orElseThrow(() -> new com.example.library.domain.exception.DomainException(401, "用户名或密码错误"));
        user.ensureCanLogin(passwordVerifier.matches(command.password(), user.getPasswordHash()));
        return new LoginView(tokenIssuer.issueToken(user), UserView.from(user));
    }

    public UserView currentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new com.example.library.domain.exception.DomainException(401, "用户不存在"));
        return UserView.from(user);
    }
}
