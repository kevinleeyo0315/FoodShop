package com.demo.security;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 不需安裝 Redis 的預設教學實作；後端重啟後資料會消失。 */
@Component
@Profile("!redis")
public class InMemoryRefreshTokenStore implements RefreshTokenStore {
    private final Map<String, Entry> tokens = new ConcurrentHashMap<>();

    @Override
    // 功能：儲存資料。
    public void save(String jti, Long userId, Instant expiresAt) {
        tokens.put(jti, new Entry(userId, expiresAt));
    }

    @Override
    // 功能：執行「exists」這個步驟並回傳處理結果。
    public boolean exists(String jti, Long userId) {
        Entry entry = tokens.get(jti);
        if (entry == null) return false;
        if (entry.expiresAt().isBefore(Instant.now())) {
            tokens.remove(jti);
            return false;
        }
        return entry.userId().equals(userId);
    }

    @Override
    // 功能：刪除指定資料。
    public void delete(String jti) {
        tokens.remove(jti);
    }

    // 功能：執行「Entry」這個步驟並回傳處理結果。
    private record Entry(Long userId, Instant expiresAt) {}
}
