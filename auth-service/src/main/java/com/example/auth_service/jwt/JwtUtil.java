package com.example.auth_service.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {
    @Getter
    private final Key secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + 3600 * 1000);

    public String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(secretKey)
                .claim("scope", "ROLE_" + role)
                .compact();
    }
}

