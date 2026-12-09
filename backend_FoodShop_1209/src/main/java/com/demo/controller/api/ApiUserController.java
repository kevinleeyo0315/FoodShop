package com.demo.controller.api;

import com.demo.entity.User;
import com.demo.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/user")
public class ApiUserController {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;
    public ApiUserController(UserRepository userRepository, BCryptPasswordEncoder encoder){
        this.userRepository = userRepository; this.encoder = encoder;
    }

    // 功能：執行「safeUser」這個步驟並回傳處理結果。
    private Map<String,Object> safeUser(User m){
        return Map.of("id", m.getId(), "username", m.getUsername(), "name", Objects.toString(m.getName(), ""),
                "address", Objects.toString(m.getAddress(), ""), "phone", Objects.toString(m.getPhone(), ""),
                "role", Objects.toString(m.getRole(), "USER"));
    }

    @PostMapping("/register")
    // 功能：建立新使用者帳號。
    public ResponseEntity<?> register(@RequestBody User m){
        if(userRepository.existsByUsername(m.getUsername()))
            return ResponseEntity.badRequest().body(Map.of("message", "此帳號已存在"));
        m.setPassword(encoder.encode(m.getPassword()));
        // 註冊 API 永遠建立一般會員，避免使用者自行傳入 ADMIN 取得管理權限。
        m.setRole("USER");
        return ResponseEntity.ok(safeUser(userRepository.save(m)));
    }

    @GetMapping("/me")
    // 功能：執行「me」這個步驟並回傳處理結果。
    public ResponseEntity<?> me(HttpSession session){
        User login = (User) session.getAttribute("loginUser");
        if(login == null) return ResponseEntity.status(401).body(Map.of("message", "尚未登入"));
        return userRepository.findById(login.getId())
                .<ResponseEntity<?>>map(m -> ResponseEntity.ok(safeUser(m)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** 修改目前登入會員的基本資料；帳號、密碼與權限不在此 API 修改。 */
    @PutMapping("/me")
    // 功能：更新既有資料。
    public ResponseEntity<?> updateMe(@RequestBody Map<String,String> body, HttpSession session){
        User login = (User) session.getAttribute("loginUser");
        if(login == null) return ResponseEntity.status(401).body(Map.of("message", "尚未登入"));

        User user = userRepository.findById(login.getId()).orElse(null);
        if(user == null) return ResponseEntity.notFound().build();

        user.setName(body.getOrDefault("name", "").trim());
        user.setAddress(body.getOrDefault("address", "").trim());
        user.setPhone(body.getOrDefault("phone", "").trim());

        User saved = userRepository.save(user);
        session.setAttribute("loginUser", saved);
        return ResponseEntity.ok(safeUser(saved));
    }

}
