package com.demo.controller.api;

import com.demo.entity.User;
import com.demo.repository.UserRepository;
import com.demo.service.UserImportService;
import com.demo.service.UserImportService.DuplicateUsernameException;
import com.demo.service.UserImportService.ImportFormatException;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/** 使用者與管理者共用的 TXT 會員匯入 API。 */
@RestController
public class ApiUserImportController {
    private final UserImportService importService;
    private final UserRepository userRepository;

    public ApiUserImportController(UserImportService importService, UserRepository userRepository) {
        this.importService = importService;
        this.userRepository = userRepository;
    }

    /** 註冊頁使用，不需先登入；前端 Register.jsx 會呼叫此方法。 */
    @PostMapping(value = "/api/user/register-file", consumes = "multipart/form-data")
    public ResponseEntity<?> userImport(@RequestPart("file") MultipartFile file) {
        return executeImport(file);
    }

    /** 管理者會員匯入頁使用；先檢查 Session 內由 JWT Filter 放入的管理者。 */
    @PostMapping(value = "/api/admin/users/import", consumes = "multipart/form-data")
    public ResponseEntity<?> adminImport(@RequestPart("file") MultipartFile file, HttpSession session) {
        User login = (User) session.getAttribute("loginUser");
        User current = login == null ? null : userRepository.findById(login.getId()).orElse(null);
        if (current == null || !"ADMIN".equalsIgnoreCase(current.getRole()))
            return ResponseEntity.status(403).body(Map.of("message", "只有管理者可以匯入會員"));
        return executeImport(file);
    }

    /** 呼叫 @Transactional Service；Service 拋例外時交易已標記 rollback。 */
    private ResponseEntity<?> executeImport(MultipartFile file) {
        try {
            int count = importService.importUsers(file);
            return ResponseEntity.ok(Map.of("message", "會員註冊成功", "count", count));
        } catch (DuplicateUsernameException | ImportFormatException error) {
            return ResponseEntity.badRequest().body(Map.of("message", error.getMessage()));
        }
    }
}
