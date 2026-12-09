package com.demo.controller.api;

import com.demo.dao.ProductDao;
import com.demo.entity.Product;
import com.demo.entity.User;
import com.demo.repository.UserRepository;
import com.demo.service.ProductImageStorageService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Map;

/** 管理者商品新增、修改、刪除及圖片上傳。 */
@RestController
@RequestMapping("/api/admin/products")
@Transactional
public class ApiAdminProductController {
    private final ProductDao productDao;
    private final UserRepository userRepository;
    private final ProductImageStorageService imageStorage;

    public ApiAdminProductController(@Qualifier("myBatisProductDao") ProductDao productDao,
            UserRepository userRepository, ProductImageStorageService imageStorage) {
        this.productDao = productDao;
        this.userRepository = userRepository;
        this.imageStorage = imageStorage;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<?> list(HttpSession session) {
        ResponseEntity<?> denied = requireAdmin(session);
        return denied == null ? ResponseEntity.ok(productDao.findAll()) : denied;
    }

    @PostMapping(consumes = "multipart/form-data")
    @Transactional
    public ResponseEntity<?> create(@RequestParam String category, @RequestParam String name,
            @RequestParam(required = false, defaultValue = "") String description,
            @RequestParam BigDecimal price, @RequestPart(name = "image", required = false) MultipartFile image,
            HttpSession session) throws Exception {
        ResponseEntity<?> denied = requireAdmin(session);
        if (denied != null) return denied;
        String validation = validate(category, name, price);
        if (validation != null) return ResponseEntity.badRequest().body(Map.of("message", validation));
        if (productDao.existsByName(name.trim()))
            return ResponseEntity.badRequest().body(Map.of("message", "商品名稱無法重複"));

        Product product = new Product(category.trim(), name.trim(), description.trim(), price, imageStorage.save(image));
        return ResponseEntity.ok(productDao.save(product));
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    @Transactional
    public ResponseEntity<?> update(@PathVariable Long id, @RequestParam String category,
            @RequestParam String name, @RequestParam(required = false, defaultValue = "") String description,
            @RequestParam BigDecimal price, @RequestPart(name = "image", required = false) MultipartFile image,
            HttpSession session) throws Exception {
        ResponseEntity<?> denied = requireAdmin(session);
        if (denied != null) return denied;
        Product product = productDao.findById(id).orElse(null);
        if (product == null) return ResponseEntity.notFound().build();
        String validation = validate(category, name, price);
        if (validation != null) return ResponseEntity.badRequest().body(Map.of("message", validation));
        if (productDao.existsByNameAndIdNot(name.trim(), id))
            return ResponseEntity.badRequest().body(Map.of("message", "商品名稱無法重複"));

        String oldImage = product.getImage();
        String newImage = imageStorage.save(image);
        product.setCategory(category.trim()); product.setName(name.trim());
        product.setDescription(description.trim()); product.setPrice(price);
        if (newImage != null) product.setImage(newImage);
        Product saved = productDao.save(product);
        if (newImage != null) imageStorage.delete(oldImage);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session) throws Exception {
        ResponseEntity<?> denied = requireAdmin(session);
        if (denied != null) return denied;
        Product product = productDao.findById(id).orElse(null);
        if (product == null) return ResponseEntity.notFound().build();
        productDao.deleteById(id);
        imageStorage.delete(product.getImage());
        return ResponseEntity.ok(Map.of("message", "商品已刪除"));
    }

    private String validate(String category, String name, BigDecimal price) {
        if (category == null || category.isBlank()) return "請輸入商品類別";
        if (name == null || name.isBlank()) return "請輸入商品名稱";
        if (price == null || price.signum() < 0) return "商品價格不可小於 0";
        return null;
    }

    private ResponseEntity<?> requireAdmin(HttpSession session) {
        User login = (User) session.getAttribute("loginUser");
        if (login == null) return ResponseEntity.status(401).body(Map.of("message", "請先登入管理者帳號"));
        User current = userRepository.findById(login.getId()).orElse(null);
        if (current == null || !"ADMIN".equalsIgnoreCase(current.getRole()))
            return ResponseEntity.status(403).body(Map.of("message", "只有管理者可以管理商品"));
        return null;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> badUpload(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(Map.of("message", error.getMessage()));
    }
}
