package com.demo.security;

import java.time.Instant;

/** Refresh Token 撤銷清單介面；實作可切換記憶體或 Redis。 */
public interface RefreshTokenStore {
    void save(String jti, Long userId, Instant expiresAt);
    boolean exists(String jti, Long userId);
    void delete(String jti);
}
