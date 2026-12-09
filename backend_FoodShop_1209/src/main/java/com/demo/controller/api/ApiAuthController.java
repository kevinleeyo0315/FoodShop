package com.demo.controller.api;

import com.demo.entity.User;
import com.demo.repository.UserRepository;
import com.demo.security.JwtKeyProvider;
import com.demo.security.JwtService;
import com.demo.security.RefreshTokenStore;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;

/**
 * 處理一般登入、管理者登入、Token 刷新、登出及 RSA 公鑰查詢。
 */
@RestController
@RequestMapping("/api/auth")
public class ApiAuthController {

    private static final String REFRESH_COOKIE = "refreshToken";

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwtService;
    private final JwtKeyProvider keyProvider;
    private final RefreshTokenStore refreshTokenStore;
    private final boolean secureCookie;

    public ApiAuthController(
            UserRepository userRepository,
            BCryptPasswordEncoder encoder,
            JwtService jwtService,
            JwtKeyProvider keyProvider,
            RefreshTokenStore refreshTokenStore,
            @Value("${app.jwt.cookie-secure:false}") boolean secureCookie) {

        this.userRepository = userRepository;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.keyProvider = keyProvider;
        this.refreshTokenStore = refreshTokenStore;
        this.secureCookie = secureCookie;
    }

    /** 一般使用者登入。 */
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> body,
            HttpServletResponse response,
            HttpSession session) {

        return authenticate(body, false, response, session);
    }

    /** 管理者登入，只允許 ADMIN。 */
    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(
            @RequestBody Map<String, String> body,
            HttpServletResponse response,
            HttpSession session) {

        return authenticate(body, true, response, session);
    }

    /** 共用登入驗證。 */
    private ResponseEntity<?> authenticate(
            Map<String, String> body,
            boolean adminOnly,
            HttpServletResponse response,
            HttpSession session) {

        String username = body.getOrDefault("username", "").trim();
        String password = body.getOrDefault("password", "");

        User user = userRepository.findByUsername(username).orElse(null);

        boolean passwordCorrect = user != null
                && encoder.matches(password, user.getPassword());

        boolean roleCorrect = !adminOnly
                || "ADMIN".equalsIgnoreCase(user == null ? null : user.getRole());

        if (!passwordCorrect || !roleCorrect) {
            String message = adminOnly
                    ? "管理者帳號或密碼錯誤"
                    : "帳號或密碼錯誤";

            return ResponseEntity.status(401)
                    .body(Map.of("message", message));
        }

        // 保留 Session，讓尚未改成 JWT 的 Controller 仍能取得登入者。
        session.setAttribute("loginUser", user);

        return ResponseEntity.ok(issueTokenPair(user, response));
    }

    /**
     * 使用 Refresh Token 取得一組新的 Access Token 與 Refresh Token。
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @RequestBody(required = false) Map<String, String> body,
            @RequestHeader(
                    value = "X-Refresh-Token",
                    required = false
            ) String headerToken,
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session) {

        String token = findRefreshToken(request, headerToken, body);

        if (token == null || token.isBlank()) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "找不到 Refresh Token"));
        }

        try {
            JwtService.TokenData data =
                    jwtService.validate(token, "refresh");

            if (!refreshTokenStore.exists(data.jti(), data.userId())) {
                return ResponseEntity.status(401).body(
                        Map.of("message", "Refresh Token 已登出、已輪替或不存在")
                );
            }

            User user = userRepository.findById(data.userId()).orElse(null);

            if (user == null) {
                refreshTokenStore.delete(data.jti());

                return ResponseEntity.status(401)
                        .body(Map.of("message", "會員不存在"));
            }

            // Token 輪替：刪除舊 Token，再產生新 Token。
            refreshTokenStore.delete(data.jti());
            session.setAttribute("loginUser", user);

            return ResponseEntity.ok(issueTokenPair(user, response));

        } catch (JwtService.JwtValidationException e) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    /** 登出並撤銷 Refresh Token。 */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestBody(required = false) Map<String, String> body,
            @RequestHeader(
                    value = "X-Refresh-Token",
                    required = false
            ) String headerToken,
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session) {

        String token = findRefreshToken(request, headerToken, body);

        if (token != null && !token.isBlank()) {
            try {
                JwtService.TokenData data =
                        jwtService.validate(token, "refresh");

                refreshTokenStore.delete(data.jti());

            } catch (JwtService.JwtValidationException ignored) {
                // Token 無效時仍繼續清除 Session 和 Cookie。
            }
        }

        session.invalidate();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                clearRefreshCookie().toString()
        );

        return ResponseEntity.ok(
                Map.of("message", "已登出並撤銷 Refresh Token")
        );
    }

    /** 回傳用來驗證 JWT 簽章的 RSA 公鑰。 */
    @GetMapping("/public-key")
    public Map<String, String> publicKey() {
        return Map.of(
                "algorithm", "RS256",
                "usage", "只用來驗證 JWT 簽章，不能用來產生合法 Token",
                "publicKeyPem", keyProvider.publicKeyPem()
        );
    }

    /** 建立 Access Token 與 Refresh Token。 */
    private Map<String, Object> issueTokenPair(
            User user,
            HttpServletResponse response) {

        String accessToken = jwtService.createAccessToken(user);
        String refreshToken = jwtService.createRefreshToken(user);

        JwtService.TokenData refreshData =
                jwtService.validate(refreshToken, "refresh");

        refreshTokenStore.save(
                refreshData.jti(),
                user.getId(),
                refreshData.expiresAt()
        );

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                createRefreshCookie(refreshToken).toString()
        );

        return Map.of(
                "tokenType", "Bearer",
                "accessToken", accessToken,
                "accessTokenExpiresInSeconds",
                jwtService.accessExpiresInSeconds(),
                "refreshTokenExpiresInSeconds",
                jwtService.refreshExpiresInSeconds(),
                "user", safeUser(user)
        );
    }

    /** 依 Cookie、Header、Body 的順序尋找 Refresh Token。 */
    private String findRefreshToken(
            HttpServletRequest request,
            String headerToken,
            Map<String, String> body) {

        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (REFRESH_COOKIE.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        if (headerToken != null && !headerToken.isBlank()) {
            return headerToken.trim();
        }

        return body == null ? null : body.get("refreshToken");
    }

    /** 建立保存 Refresh Token 的 HttpOnly Cookie。 */
    private ResponseCookie createRefreshCookie(String value) {
        return buildRefreshCookie(
                value,
                Duration.ofSeconds(jwtService.refreshExpiresInSeconds())
        );
    }

    /** 建立立即過期的 Cookie，通知瀏覽器刪除 Refresh Token。 */
    private ResponseCookie clearRefreshCookie() {
        return buildRefreshCookie("", Duration.ZERO);
    }

    /** 建立 Refresh Token Cookie 的共用設定。 */
    private ResponseCookie buildRefreshCookie(
            String value,
            Duration maxAge) {

        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(maxAge)
                .build();
    }

    /** 回傳安全的使用者資料，不包含密碼。 */
    private Map<String, Object> safeUser(User user) {
        return Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "name", Objects.toString(user.getName(), ""),
                "address", Objects.toString(user.getAddress(), ""),
                "phone", Objects.toString(user.getPhone(), ""),
                "role", Objects.toString(user.getRole(), "USER")
        );
    }
}