package com.demo;

import com.demo.entity.Product;
import com.demo.entity.User;
import com.demo.repository.ProductRepository;
import com.demo.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.math.BigDecimal;
import java.util.List;

@SpringBootApplication
public class FoodOrderApplication extends SpringBootServletInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${app.admin.password:}")
    private String initialAdminPassword;

    public FoodOrderApplication(ProductRepository productRepository,
            UserRepository userRepository,
            BCryptPasswordEncoder passwordEncoder) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 功能：執行「main」這個步驟並回傳處理結果。
    public static void main(String[] args) {
        SpringApplication.run(FoodOrderApplication.class, args);
    }

    @Override
    // 功能：執行「configure」這個步驟並回傳處理結果。
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(FoodOrderApplication.class);
    }

    // 啟動 Spring Boot 後自動檢查資料庫。
    // product 資料表沒有資料時，才把預設餐點寫入 MySQL。
    @Override
    // 功能：執行「run」這個步驟並回傳處理結果。
    public void run(String... args) throws Exception {
        // 舊資料庫新增 role 欄位後，補上既有帳號的預設權限。
        for (User user : userRepository.findAll()) {
            if (user.getRole() == null || user.getRole().isBlank()) {
                user.setRole("admin".equalsIgnoreCase(user.getUsername()) ? "ADMIN" : "USER");
                userRepository.save(user);
            }
        }

        // 僅在有設定初始密碼且 admin 尚不存在時建立，不覆寫既有帳號。
        if (!initialAdminPassword.isBlank() && !userRepository.existsByUsername("admin")) {
            User admin = new User("admin", passwordEncoder.encode(initialAdminPassword),
                    "系統管理者", "", "");
            admin.setRole("ADMIN");
            userRepository.save(admin);
            System.out.println("=== 已建立管理者帳號：admin ===");
        }

        if (productRepository.count() == 0) {
            productRepository.saveAll(List.of(
                new Product("義大利麵", "奶油培根蛋黃義大利麵", "香濃奶油醬、培根與蛋黃的經典組合", new BigDecimal("240.00"), "menu/cream_bacon_egg_pasta.png"),
                new Product("義大利麵", "波隆那肉醬義大利麵", "慢燉牛肉醬融合番茄香氣，搭配起司與羅勒", new BigDecimal("220.00"), "menu/bolognese_pasta.png"),
                new Product("丼飯", "照燒雞腿丼飯", "特製照燒雞腿搭配溫泉蛋與時蔬", new BigDecimal("200.00"), "menu/teriyaki_chicken_don.png"),
                new Product("丼飯", "蔥鹽牛肉丼飯", "鹽蔥香氣襯托牛肉鮮甜，搭配溫泉蛋", new BigDecimal("220.00"), "menu/scallion_beef_don.png"),
                new Product("沙拉", "香煎雞胸鮮蔬沙拉", "香煎雞胸搭配當季鮮蔬與爽口生菜", new BigDecimal("190.00"), "menu/grilled_chicken_salad.png"),
                new Product("沙拉", "鮮蝦酪梨沙拉", "鮮蝦、酪梨與爽脆生菜的清爽組合", new BigDecimal("230.00"), "menu/shrimp_avocado_salad.png"),
                new Product("甜點", "焦糖布丁", "滑嫩布丁搭配微苦焦糖醬", new BigDecimal("90.00"), "menu/caramel_pudding.png"),
                new Product("甜點", "巴斯克乳酪蛋糕", "焦香表面與濃郁綿密乳酪內餡", new BigDecimal("130.00"), "menu/basque_cheesecake.png"),
                new Product("飲料", "蜂蜜檸檬氣泡飲", "蜂蜜與鮮切檸檬搭配清爽氣泡", new BigDecimal("80.00"), "menu/honey_lemon_soda.png"),
                new Product("飲料", "黑糖珍珠鮮奶", "黑糖珍珠搭配香醇鮮奶與冰塊", new BigDecimal("95.00"), "menu/brown_sugar_boba_milk.png")
            ));
            System.out.println("=== 預設餐點資料已由 Java CommandLineRunner 寫入資料庫 ===");
        }
    }
}
