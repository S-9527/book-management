package com.example.library.application.port;

import com.example.library.domain.model.User;

/**
 * 出站端口：签发访问令牌。
 */
public interface TokenIssuer {

    String issueToken(User user);
}
