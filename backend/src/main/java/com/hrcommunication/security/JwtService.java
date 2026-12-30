package com.hrcommunication.security;

import com.hrcommunication.config.AppProperties;
import com.hrcommunication.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Slf4j
@Service
public class JwtService {

    private static final String VERSION_CLAIM = "ver";

    private final SecretKey key;
    private final Duration lifetime;

    public JwtService(AppProperties properties) {
        String secret = properties.jwt().secret();
        if (StringUtils.hasText(secret)) {
            this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        } else {
            log.warn("JWT_SECRET is not set. Using a random key, so everyone is signed out when the server restarts.");
            this.key = Jwts.SIG.HS256.key().build();
        }
        this.lifetime = Duration.ofMinutes(properties.jwt().expirationMinutes());
    }

    public String createToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim(VERSION_CLAIM, user.getTokenVersion())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(lifetime)))
                .signWith(key)
                .compact();
    }

    /** Checks signature and expiry. Throws a JwtException when the token is not valid. */
    public TokenData parse(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return new TokenData(Long.valueOf(claims.getSubject()), claims.get(VERSION_CLAIM, Integer.class));
    }

    public record TokenData(Long userId, Integer version) {
    }
}
