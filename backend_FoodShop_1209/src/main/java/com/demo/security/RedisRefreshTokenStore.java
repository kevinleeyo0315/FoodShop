package com.demo.security;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/** 啟用 redis profile 時，把 Refresh Token 的 jti 與 TTL 存到 Redis。 */
@Component
@Profile("redis")
public class RedisRefreshTokenStore implements RefreshTokenStore {
    private static final String PREFIX = "foodshop:refresh:";
    private final StringRedisTemplate redis;

    public RedisRefreshTokenStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    // 功能：儲存資料。
    public void save(String jti, Long userId, Instant expiresAt) {
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if (!ttl.isNegative() && !ttl.isZero()) {
            redis.opsForValue().set(PREFIX + jti, String.valueOf(userId), ttl);
        }
    }

    @Override
    // 功能：執行「exists」這個步驟並回傳處理結果。
    public boolean exists(String jti, Long userId) {
        return String.valueOf(userId).equals(redis.opsForValue().get(PREFIX + jti));
    }

    @Override
    // 功能：刪除指定資料。
    public void delete(String jti) {
        redis.delete(PREFIX + jti);
    }
}
