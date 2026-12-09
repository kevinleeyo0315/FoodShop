package com.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** 管理商品圖片檔案；所有公開檔案操作都在交易方法中執行。 */
@Service
@Transactional
public class ProductImageStorageService {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private final Path uploadDirectory;

    public ProductImageStorageService(@Value("${app.upload-dir:uploads/products}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    /** 儲存圖片並回傳前端可使用的相對網址，例如 /uploads/products/xxx.png。 */
    @Transactional
    public String save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(contentType)) throw new IllegalArgumentException("圖片只接受 JPG、PNG、WEBP 或 GIF");

        String original = file.getOriginalFilename() == null ? "image" : Path.of(file.getOriginalFilename()).getFileName().toString();
        String extension = original.contains(".") ? original.substring(original.lastIndexOf('.')).toLowerCase(Locale.ROOT) : extensionFor(contentType);
        Files.createDirectories(uploadDirectory);
        String filename = UUID.randomUUID() + extension;
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, uploadDirectory.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        }
        return "/uploads/products/" + filename;
    }

    /** 只刪除本系統上傳目錄內的舊圖片，不會刪除內建商品圖。 */
    @Transactional
    public void delete(String imagePath) throws IOException {
        if (imagePath == null || !imagePath.startsWith("/uploads/products/")) return;
        String filename = Path.of(imagePath).getFileName().toString();
        Path target = uploadDirectory.resolve(filename).normalize();
        if (target.startsWith(uploadDirectory)) Files.deleteIfExists(target);
    }

    private String extensionFor(String contentType) {
        return switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".png";
        };
    }
}
