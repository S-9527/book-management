package com.example.library.infrastructure.security;

import com.example.library.application.port.TokenIssuer;
import com.example.library.domain.model.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Configuration
public class JwtConfig {

    private final JwtProperties properties;
    private final SecretKey secretKey;

    public JwtConfig(JwtProperties properties) {
        this.properties = properties;
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(properties.getSecret());
        } catch (IllegalArgumentException ex) {
            keyBytes = properties.getSecret().getBytes(StandardCharsets.UTF_8);
        }
        if (keyBytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret must decode to at least 32 bytes for HS256");
        }
        this.secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return NimbusJwtEncoder.withSecretKey(secretKey).algorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(properties.getIssuer()));
        return decoder;
    }

    @Bean
    public TokenIssuer tokenIssuer(JwtEncoder jwtEncoder, JwtProperties properties) {
        return new TokenIssuer() {
            @Override
            public String issueToken(User user) {
                Instant now = Instant.now();
                Instant expiresAt = now.plus(properties.getAccessTokenTtl());
                JwtClaimsSet claims = JwtClaimsSet.builder()
                        .issuer(properties.getIssuer())
                        .issuedAt(now)
                        .expiresAt(expiresAt)
                        .subject(String.valueOf(user.getId()))
                        .claim("username", user.getUsername())
                        .claim("nickname", user.getNickname())
                        .claim("role", user.getRole().name())
                        .build();
                JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
                return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
            }
        };
    }
}
