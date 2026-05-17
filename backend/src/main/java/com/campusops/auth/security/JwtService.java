package com.campusops.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey key;
    private final Duration accessTokenTtl;

    public JwtService(
            @Value("${app.security.jwt.secret}") String secret,
            @Value("${app.security.jwt.access-token-minutes:30}") long accessTokenMinutes
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenTtl = Duration.ofMinutes(accessTokenMinutes);
    }

    public String createAccessToken(AuthPrincipal principal) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(accessTokenTtl);

        return Jwts.builder()
                .subject(principal.userId().toString())
                .claim("email", principal.email())
                .claim("collegeId", principal.collegeId() == null ? null : principal.collegeId().toString())
                .claim("activeRole", principal.activeRole())
                .claim("roles", principal.roles())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(key)
                .compact();
    }

    public AuthPrincipal parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String collegeId = claims.get("collegeId", String.class);

        return new AuthPrincipal(
                UUID.fromString(claims.getSubject()),
                collegeId == null ? null : UUID.fromString(collegeId),
                claims.get("email", String.class),
                claims.get("activeRole", String.class),
                claims.get("roles", List.class)
        );
    }
}
