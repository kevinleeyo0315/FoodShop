# FoodOrderUserCart - Spring Data JPA Repository 版

## JWT / RSA / Refresh Token

- 一般登入：`POST /api/auth/login`
- 管理者登入：`POST /api/auth/admin/login`
- 更新 Token：`POST /api/auth/refresh`
- 登出撤銷：`POST /api/auth/logout`
- 公開 RSA 公鑰：`GET /api/auth/public-key`
- 受保護 API 必須傳入：`Authorization: Bearer <accessToken>`
- Access Token 預設 15 分鐘；Refresh Token 預設 7 天並使用 HttpOnly Cookie。
- JWT 使用 RS256 非對稱簽章。Payload 只是 Base64URL 編碼，不是加密內容。
- RSA 私鑰只在後端記憶體產生及保存；後端重啟後舊 Token 會失效。

### 可選 Redis

預設使用 `InMemoryRefreshTokenStore`，不用先安裝 Redis。要改用 Redis：

1. 啟動本機 Redis（預設 `localhost:6379`）。
2. 在 `application.properties` 設定 `spring.profiles.active=redis`。
3. 重新啟動 Spring Boot。

Redis 只保存 Refresh Token 的 `jti -> userId` 與 TTL，不保存密碼及 RSA 私鑰。

## Postman

ZIP 根目錄的 `postman` 資料夾包含可直接 Import 的 Collection 與 Environment。
先選取 `FoodShop Local` Environment，再依 01、02、03 資料夾順序執行。

## 本次修改

- JDK 21 / Spring Boot 3.3.5 / JSP / MySQL 8
- JDBC DAO 改為 Spring Data JPA `@Repository`
- `ProductRepository`、`UserRepository`、`OrderRepository`、`OrderItemRepository` 都繼承 `JpaRepository`
- Entity 使用 `@Entity` / `@Table` / `@Id` / `@GeneratedValue`
- `FoodOrderApplication implements CommandLineRunner`
- 啟動後會執行：`if (productRepository.count() == 0) { ... }`
- 商品預設資料直接寫在 Java `run()` 中，不再依賴 SQL INSERT
- 訂單建立改由 `OrderService` + `@Transactional` 處理

## CRUD 對照

Spring Data JPA 已提供：

- Create：`repository.save(entity)`
- Read：`repository.findById(id)`、`repository.findAll()`
- Update：先查出 Entity、修改欄位，再 `repository.save(entity)`
- Delete：`repository.deleteById(id)`

使用者 Controller 已示範上述 CRUD。

## 預設商品資料的位置

`src/main/java/com/demo/FoodOrderApplication.java`

```java
@Override
public void run(String... args) throws Exception {
    if (productRepository.count() == 0) {
        productRepository.saveAll(...);
    }
}
```

## MySQL

預設：

- database: company
- username: root
- 密碼：請依照根目錄 README 建立本機設定，勿提交真實密碼

如你的 MySQL 密碼不同，請修改：
`application-local.properties`（先由 `application-local.properties.example` 複製，且不要上傳）

## 執行

1. 啟動 MySQL 8.0
2. Eclipse 匯入 Existing Maven Project
3. Maven Update Project
4. Run As -> Spring Boot App
5. 開啟 http://localhost:8080/

## 舊 JDBC DAO

原本的 DAO/DAOImpl 已保留在專案根目錄 `legacy-jdbc-dao/` 作為學習對照，但不參與編譯。
