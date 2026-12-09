package com.demo.security;

import com.demo.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/** 建立及驗證 RS256 Access Token / Refresh Token。 */
@Service
public class JwtService {
    private final JwtKeyProvider keyProvider;
    private final String issuer;
    private final Duration accessLifetime;
    private final Duration refreshLifetime;

    public JwtService(JwtKeyProvider keyProvider,
            @Value("${app.jwt.issuer:food-shop-demo}") String issuer,
            @Value("${app.jwt.access-minutes:15}") long accessMinutes,
            @Value("${app.jwt.refresh-days:7}") long refreshDays) {
        this.keyProvider = keyProvider;
        this.issuer = issuer;
        this.accessLifetime = Duration.ofMinutes(accessMinutes);
        this.refreshLifetime = Duration.ofDays(refreshDays);
    }

    // 功能：建立新資料。
    public String createAccessToken(User user) {
        return createToken(user, "access", accessLifetime);
    }

    // 功能：建立新資料。
    public String createRefreshToken(User user) {
        return createToken(user, "refresh", refreshLifetime);
    }

    // 功能：建立新資料。
    private String createToken(User user, String tokenType, Duration lifetime) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(issuer)
                .subject(String.valueOf(user.getId()))
                .claim("username", user.getUsername())
                .claim("role", user.getRole())
                .claim("tokenType", tokenType)
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(lifetime)))
                .signWith(keyProvider.privateKey(), Jwts.SIG.RS256)
                .compact();
    }

    // 功能：執行「validate」這個步驟並回傳處理結果。
    public TokenData validate(String token, String expectedType) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(keyProvider.publicKey())
                    .requireIssuer(issuer)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String tokenType = claims.get("tokenType", String.class);
            if (!expectedType.equals(tokenType)) {
                throw new JwtValidationException("Token 類型錯誤");
            }

            return new TokenData(
                    Long.valueOf(claims.getSubject()),
                    claims.get("username", String.class),
                    claims.get("role", String.class),
                    tokenType,
                    claims.getId(),
                    claims.getExpiration().toInstant());
        } catch (JwtValidationException e) {
            throw e;
        } catch (JwtException | IllegalArgumentException e) {
            throw new JwtValidationException("JWT 無效、已過期或簽章不正確", e);
        }
    }

    // 功能：執行「accessExpiresInSeconds」這個步驟並回傳處理結果。
    public long accessExpiresInSeconds() {
        return accessLifetime.toSeconds();
    }

    // 功能：重新載入最新狀態。
    public long refreshExpiresInSeconds() {
        return refreshLifetime.toSeconds();
    }

    public record TokenData(Long userId, String username, String role,
            String tokenType, String jti, Instant expiresAt) {}

    public static class JwtValidationException extends RuntimeException {
        public JwtValidationException(String message) { super(message); }
        public JwtValidationException(String message, Throwable cause) { super(message, cause); }
    }
}
