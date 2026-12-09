package com.demo.security;

import com.demo.entity.User;
import com.demo.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 所有受保護的 /api 請求都必須帶 Authorization: Bearer access-token。
 * 驗證成功後才把 User 放入 Session，供舊有 Controller 與購物車程式沿用。
 * 因此 Session 只是購物車容器，不再是登入憑證。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    // 功能：執行「shouldNotFilter」這個步驟並回傳處理結果。
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // getServletPath 不含 WAR context path，部署成 /food-order-user-cart 時仍能正確保護 /api。
        String path = request.getServletPath();
        return "OPTIONS".equalsIgnoreCase(request.getMethod())
        		|| !path.startsWith("/api/")
                || path.startsWith("/api/auth/")
                || path.equals("/api/user/register")
                || path.equals("/api/user/register-file")
                || path.startsWith("/uploads/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            unauthorized(response, "缺少 Authorization: Bearer Access Token");
            return;
        }

        try {
            String token = authorization.substring(7).trim();
            JwtService.TokenData data = jwtService.validate(token, "access");
            User user = userRepository.findById(data.userId()).orElse(null);
            if (user == null) {
                unauthorized(response, "Token 對應的會員不存在");
                return;
            }

            // 每次都讀取資料庫中的最新 role，不完全相信 Token 內可能過期的權限資料。
            request.setAttribute("authUser", user);
            request.getSession(true).setAttribute("loginUser", user);
            filterChain.doFilter(request, response);
        } catch (JwtService.JwtValidationException e) {
            unauthorized(response, e.getMessage());
        }
    }

    // 功能：執行「unauthorized」這個步驟並回傳處理結果。
    private void unauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:5173");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        String safeMessage = message == null ? "驗證失敗" : message.replace("\\", "\\\\").replace("\"", "\\\"");
        response.getWriter().write("{\"message\":\"" + safeMessage + "\"}");
    }
}
