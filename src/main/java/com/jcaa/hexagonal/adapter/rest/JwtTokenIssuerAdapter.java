package com.jcaa.hexagonal.adapter.rest;

import com.jcaa.hexagonal.adapter.rest.config.JwtProperties;
import com.jcaa.hexagonal.core.port.TokenIssuerPort;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenIssuerAdapter implements TokenIssuerPort {
    
    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;
    
    public JwtTokenIssuerAdapter(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }
    
    @Override
    public String generateToken(UUID userId, String userName, String role) {
        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(jwtProperties.getAccessTokenExpMinutes() * 60L);
        
        return Jwts.builder()
                .subject(userId.toString())
                .claim("userName", userName)
                .claim("role", role)
                .issuer(jwtProperties.getIssuer())
                .audience().add(jwtProperties.getAudience()).and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(secretKey)
                .compact();
    }
    
    @Override
    public boolean validateToken(String token) {
        return parseClaims(token) != null;
    }
    
    @Override
    public UUID getUserIdFromToken(String token) {
        Claims claims = parseClaims(token);
        if (claims == null) {
            return null;
        }
        try {
            return UUID.fromString(claims.getSubject());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
    
    @Override
    public String getUserNameFromToken(String token) {
        Claims claims = parseClaims(token);
        return claims != null ? claims.get("userName", String.class) : null;
    }
    
    @Override
    public String getRoleFromToken(String token) {
        Claims claims = parseClaims(token);
        return claims != null ? claims.get("role", String.class) : null;
    }
    
    @Override
    public long getExpirationTimeFromToken(String token) {
        Claims claims = parseClaims(token);
        return claims != null && claims.getExpiration() != null
                ? claims.getExpiration().getTime()
                : 0L;
    }
    
    private Claims parseClaims(String token) {
        try {
            return parser()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
    
    private JwtParser parser() {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build();
    }
}
