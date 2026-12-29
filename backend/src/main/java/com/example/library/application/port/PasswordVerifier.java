package com.example.library.application.port;

/**
 * 出站端口：校验密码是否与存储的哈希匹配。
 */
public interface PasswordVerifier {

    boolean matches(String rawPassword, String encodedPassword);
}
