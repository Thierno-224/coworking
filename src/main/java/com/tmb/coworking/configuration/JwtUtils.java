package com.tmb.coworking.configuration;

import com.tmb.coworking.user.CustomUserDetailService.Account;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtils {
    private final SecretKey key;
    private final JwtParser parser;
    private final long expirationTime;

    public JwtUtils(@Value("${app.secret-key}") String secret,
                    @Value("${app.expiration-time}") long expirationTime) {
        this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        this.parser = Jwts.parser().verifyWith(key).build();
        this.expirationTime = expirationTime;
    }

    public String generateToken(Account account) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(account.getId().toString())
                .claim("role", account.getAuthorities().iterator().next().getAuthority())
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationTime))
                .signWith(key)
                .compact();
    }

    public Long extractUserId(String token) {
        Claims claims = parser.parseSignedClaims(token).getPayload();
        if (claims.getExpiration() == null) throw new JwtException("Expiration manquante.");
        return Long.valueOf(claims.getSubject());
    }
}
