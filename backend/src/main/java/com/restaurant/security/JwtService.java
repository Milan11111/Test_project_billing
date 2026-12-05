package com.restaurant.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Issues and validates short-lived signed access tokens for the restaurant API. */
@Service
public class JwtService {
    private final SecretKey key; private final long expirationMinutes;
    /** Creates the token service using application configuration. */
    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-minutes:30}") long expirationMinutes) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) throw new IllegalArgumentException("JWT_SECRET must contain at least 32 bytes");
        this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expirationMinutes=expirationMinutes;
    }
    /** Creates an access token for a user and assigned authorities. */
    public String issue(long userId, String username, long branchId, List<String> roles) {
        Instant now=Instant.now(); return Jwts.builder().subject(Long.toString(userId)).claim("username",username).claim("branchId",branchId).claim("roles",roles).issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(expirationMinutes*60))).signWith(key).compact();
    }
    /** Returns the configured access-token lifetime in seconds. */
    public long expirationSeconds() { return expirationMinutes * 60; }
    /** Parses and validates a signed access token. */
    public io.jsonwebtoken.Claims parse(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
}
