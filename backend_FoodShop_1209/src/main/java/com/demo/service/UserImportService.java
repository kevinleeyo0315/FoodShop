package com.demo.service;

import com.demo.entity.User;
import com.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** 解析 TXT 會員資料並以單一資料庫交易完成整批註冊。 */
@Service
public class UserImportService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    public UserImportService(UserRepository userRepository,
            BCryptPasswordEncoder passwordEncoder, ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = objectMapper;
    }

    /**
     * Controller 會把上傳檔案帶到這裡。
     * @Transactional 代表本方法內任何 RuntimeException 都會 rollback。
     * 流程：解析全部資料 → 檢查全部 username → 加密密碼 → saveAllAndFlush。
     */
    @Transactional
    public int importUsers(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ImportFormatException("請選擇 TXT 檔案");
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        if (!filename.toLowerCase(Locale.ROOT).endsWith(".txt"))
            throw new ImportFormatException("只接受 TXT 檔案");

        List<ImportRow> rows = parse(readText(file));
        if (rows.isEmpty()) throw new ImportFormatException("TXT 檔案沒有會員資料");

        // 先檢查同一份檔案內是否重複，再檢查資料庫；任一重複即丟例外 rollback。
        Set<String> usernames = new HashSet<>();
        for (ImportRow row : rows) {
            validate(row);
            String key = row.username().toLowerCase(Locale.ROOT);
            if (!usernames.add(key) || userRepository.existsByUsername(row.username()))
                throw new DuplicateUsernameException();
        }

        List<User> users = rows.stream().map(row -> {
            User user = new User(row.username(), passwordEncoder.encode(row.password()),
                    row.name(), emptyToNull(row.address()), emptyToNull(row.phone()));
            user.setRole("USER");
            return user;
        }).toList();

        try {
            userRepository.saveAllAndFlush(users);
            return users.size();
        } catch (DataIntegrityViolationException error) {
            // 防止同时请求在检查完成后插入相同 username；数据库 UQ 失败同样 rollback。
            throw new DuplicateUsernameException();
        }
    }

    private String readText(MultipartFile file) {
        try {
            return new String(file.getBytes(), StandardCharsets.UTF_8).replace("\uFEFF", "").trim();
        } catch (IOException error) {
            throw new ImportFormatException("TXT 檔案讀取失敗");
        }
    }

    /** 第一個非空白字元是 { 或 [ 時使用 JSON；否則使用依位置排列的逗號格式。 */
    private List<ImportRow> parse(String text) {
        if (text.startsWith("{") || text.startsWith("[")) return parseJson(text);
        return parsePositionText(text);
    }

    /**
     * 支援一個 JSON 物件或 JSON 陣列。
     * 額外將 "address":, 與 "phone":} 這類省略值轉成 null。
     */
    private List<ImportRow> parseJson(String text) {
        try {
            String lenientJson = text.replaceAll(":\\s*(?=[,}])", ":null");
            JsonNode root = objectMapper.readTree(lenientJson);
            List<ImportRow> rows = new ArrayList<>();
            if (root.isArray()) root.forEach(node -> rows.add(jsonRow(node)));
            else if (root.isObject()) rows.add(jsonRow(root));
            else throw new ImportFormatException("JSON 必須是物件或陣列");
            return rows;
        } catch (IOException error) {
            throw new ImportFormatException("JSON 格式錯誤");
        }
    }

    private ImportRow jsonRow(JsonNode node) {
        return new ImportRow(text(node, "username"), text(node, "password"), text(node, "name"),
                nullableText(node, "address"), nullableText(node, "phone"));
    }

    /** 每一行依序為 username,password,name,address,phone；空欄位轉成 null。 */
    private List<ImportRow> parsePositionText(String text) {
        List<ImportRow> rows = new ArrayList<>();
        for (String line : text.split("\\R")) {
            if (line.isBlank()) continue;
            List<String> values = csvValues(line);
            if (values.size() != 5)
                throw new ImportFormatException("每行必須有 username,password,name,address,phone 共 5 個位置");
            if ("username".equalsIgnoreCase(values.get(0).trim())) continue;
            rows.add(new ImportRow(values.get(0).trim(), values.get(1).trim(), values.get(2).trim(),
                    emptyToNull(values.get(3)), emptyToNull(values.get(4))));
        }
        return rows;
    }

    /** 簡單 CSV 解析：支援 "Kevin,Lee" 以及雙引號內用 "" 表示一個引號。 */
    private List<String> csvValues(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (current == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"'); i++;
                } else quoted = !quoted;
            } else if (current == ',' && !quoted) {
                values.add(value.toString().trim()); value.setLength(0);
            } else value.append(current);
        }
        if (quoted) throw new ImportFormatException("雙引號沒有成對");
        values.add(value.toString().trim());
        return values;
    }

    private void validate(ImportRow row) {
        if (row.username() == null || row.username().isBlank()) throw new ImportFormatException("username 不可空白");
        if (row.password() == null || row.password().isBlank()) throw new ImportFormatException("password 不可空白");
        if (row.name() == null || row.name().isBlank()) throw new ImportFormatException("name 不可空白");
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asText().trim();
    }
    private String nullableText(JsonNode node, String field) { return emptyToNull(text(node, field)); }
    private String emptyToNull(String value) { return value == null || value.trim().isEmpty() ? null : value.trim(); }

    private record ImportRow(String username, String password, String name, String address, String phone) {}

    /** RuntimeException 會觸發 @Transactional rollback。 */
    public static class DuplicateUsernameException extends RuntimeException {
        public DuplicateUsernameException() { super("username無法重複，整批資料已取消"); }
    }
    public static class ImportFormatException extends RuntimeException {
        public ImportFormatException(String message) { super(message); }
    }
}
