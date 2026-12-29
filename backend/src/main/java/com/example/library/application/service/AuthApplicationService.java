package com.example.library.application.service;

import com.example.library.application.dto.command.LoginCommand;
import com.example.library.application.dto.view.LoginView;
import com.example.library.application.dto.view.UserView;
import com.example.library.application.port.PasswordVerifier;
import com.example.library.application.port.TokenIssuer;
import com.example.library.domain.exception.DomainException;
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
                .orElseThrow(() -> new DomainException(401, "用户名或密码错误"));
        if (!passwordVerifier.matches(command.password(), user.getPasswordHash())) {
            throw new DomainException(401, "用户名或密码错误");
        }
        if (!user.isActive()) {
            throw new DomainException(403, "账号已被禁用");
        }
        return new LoginView(tokenIssuer.issueToken(user), UserView.from(user));
    }

    public UserView currentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new DomainException(401, "用户不存在"));
        return UserView.from(user);
    }
}
