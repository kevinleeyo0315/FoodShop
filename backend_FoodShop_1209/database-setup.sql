-- 此版本改用 Spring Data JPA。
-- 通常不需要手動執行本檔，Hibernate 會依 @Entity 自動建立/更新資料表。
-- application.properties 已設定 createDatabaseIfNotExist=true 與 spring.jpa.hibernate.ddl-auto=update。
-- 預設商品資料則由 FoodOrderApplication.run() + productRepository.count()==0 自動新增。

CREATE DATABASE IF NOT EXISTS company CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
