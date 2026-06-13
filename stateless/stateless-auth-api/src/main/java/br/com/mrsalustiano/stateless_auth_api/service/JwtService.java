package br.com.mrsalustiano.stateless_auth_api.service;

import br.com.mrsalustiano.stateless_auth_api.dto.AuthResponse;
import br.com.mrsalustiano.stateless_auth_api.exception.AuthenticationException;
import br.com.mrsalustiano.stateless_auth_api.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {

    @Value("${app.token.secret-key}")
    private String secretKey;

    @Value("${app.token.expiration-minutes}")
    private Integer expirationMinutes;

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String AUTHORIZATION_HEADER = "Authorization";

    @PostConstruct
    public void validateSecret() {

        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("app.token.secret-key is required");
        }

        if (expirationMinutes == null || expirationMinutes <= 0) {
            throw new IllegalStateException("app.token.expiration-hours must be greater than zero");
        }

        getSigningKey();
    }

    public String extractUsername(String token) {
        return  extractClaims(token).getSubject();
    }


    public String generateToken(User user) {
        return Jwts.builder()
                .id(UUID.randomUUID().toString()) // jti)
                .issuer("auth-api")
                .claim("username", user.getUsername())
                .subject(user.getUsername())
                .issuedAt(new Date())
                .expiration(generateExpirationDate())
                .signWith(getSigningKey())
                .compact();
    }

    private Date generateExpirationDate() {
        return Date.from(
                LocalDateTime.now()
                        .plusMinutes(expirationMinutes)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
        );
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public void validateToken(String token) {
        try {
            log.info("Validating token: {}", token);

            extractClaims(token);
        } catch (ExpiredJwtException e) {
            log.warn("Token expired: {}", e.getMessage());
            throw new AuthenticationException("Token expired");

        } catch (JwtException e) {
            log.warn("Token validation failed: {}", e.getMessage());
            throw new AuthenticationException("Invalid token");
        }
    }

    public String extractToken(String authorizationHeader) {

        if (!authorizationHeader.startsWith(BEARER_PREFIX)) {
            throw new AuthenticationException("Invalid authorization header");
        }

        return authorizationHeader.substring(BEARER_PREFIX.length());
    }

    public boolean isTokenValid(String token) {
        try {
            validateToken(token);
            return true;
        } catch (AuthenticationException e) {
            return false;
        }
    }

    public Claims extractClaims(String token) {
        log.info("Extracting claims from token: {}", token);

        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(normalizeToken(token))
                    .getPayload();

        } catch (ExpiredJwtException e) {
            log.warn("Token expired");
            throw new AuthenticationException("Token expired");

        } catch (JwtException e) {
            log.warn("Invalid token");
            throw new AuthenticationException("Invalid token");
        }
    }

    public String normalizeToken(String token) {

        if (token == null || token.isBlank()) {
            throw new AuthenticationException("Token is missing");
        }

        if (token.startsWith("Bearer ")) {
            return token.substring(7);
        }

        return token;
    }


    public AuthResponse extractProfile(String token) {

        Claims claims = extractClaims(token);

        return new AuthResponse(
                claims.getId(),
                claims.getSubject(),
                claims.getIssuer(),
                claims.getIssuedAt(),
                claims.getExpiration()
        );
    }
}
