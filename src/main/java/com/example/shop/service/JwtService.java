package com.example.shop.service;

import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.shop.models.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class JwtService {
    private final SecretKey secretKey;
    private final int validSeconds;
    private final JwtParser jwtParser;

    public JwtService(
            @Value("${jwt.secretKey}") String secretKeyStr,
            @Value("${jwt.validSeconds:3600}") int validSeconds) {
        this.secretKey = Keys.hmacShaKeyFor(secretKeyStr.getBytes());
        this.jwtParser = Jwts.parser().verifyWith(secretKey).build();
        this.validSeconds = validSeconds;
    }

    @PostConstruct
    public void init() {
        // We want to check if the variables are loaded, else fail fast
        if (this.validSeconds <= 0) {
            throw new IllegalStateException(
                    "JWT Configuration Error: 'jwt.validSeconds' must be greater than 0. " +
                            "Current value: " + this.validSeconds);
        }

        if (this.secretKey.getEncoded().length < 32) {
            throw new IllegalStateException(
                    "JWT Configuration Error: 'jwt.secretKey' is too short for HMAC-SHA algorithms.");
        }
    }

    public String createLoginAccessToken(User user) {
        Instant now = Instant.now();
        Date expirationDate = Date.from(now.plusSeconds(this.validSeconds));

        // 準備 payload 內容
        Claims claims = Jwts.claims()
                .issuedAt(new Date())
                .expiration(expirationDate)
                .add("username", user.getUsername())
                .add("authorities", user.getAuthorities())
                .build();

        // 簽名後產生 JWT
        return Jwts.builder()
                .claims(claims)
                .signWith(secretKey)
                .compact();
    }

    public Claims parseToken(String jwt) throws JwtException {
        return jwtParser.parseSignedClaims(jwt).getPayload();
    }

    public boolean isTokenValid(String token, String username) {
        var payload = this.parseToken(token);
        return (payload.get("username").equals(username));
    }
}