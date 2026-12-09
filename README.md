# FoodShop 餐飲訂購系統

以前後端分離方式實作的餐飲訂購練習專案。
使用者可以瀏覽商品、管理購物車、建立訂單與下載報表；管理者可以管理商品並查詢訂單。
前端以 React 建立操作介面，後端以 Spring Boot 提供 API，並使用 MySQL 保存資料。
透過DAO方式以 @Qualifier 指定 MyBatis 實作，也可以額外提供 JPA 實作。
以BCrypt比對密碼，驗證成功後再簽發Access Token，並使用 HttpOnly Cookie 保存 Refresh Token。

## 使用技術

- 前端：React、Vite、JavaScript
- 後端：Java 21、Spring Boot、JPA、MyBatis、JWT、BCrypt、JasperReports

  資料存取：Spring Data JPA、MyBatis
- 資料庫與工具：MySQL、Maven

- 前後端溝通：HTTP、REST API、JSON

- 驗證：JWT（RS256）、BCrypt、HttpSession

- 報表：JasperReports、JRXML

- 建置與部署：Maven、Docker

## 專案結構

- `backend_FoodShop_0915`：Spring Boot 後端
- `frontend_FoodShop_0915`：React 前端

## 結構圖

```text
FoodShop/
├── README.md
├── .gitignore
├── backend_FoodShop_0915/
│   ├── pom.xml
│   ├── application-local.properties.example
│   └── src/main/
│       ├── java/com/demo/
│       │   ├── controller/    # 控制器及 API
│       │   ├── service/       # 業務邏輯
│       │   ├── dao/           # DAO 介面及實作
│       │   ├── mapper/        # MyBatis Mapper
│       │   ├── repository/    # JPA Repository
│       │   ├── entity/        # 資料實體
│       │   └── security/      # JWT 驗證相關程式
│       └── resources/         # 設定及 Mapper XML
└── frontend_FoodShop_0915/
    ├── package.json
    └── src/
        ├── pages/             # 頁面
        ├── components/        # 共用元件
        └── services/          # API 呼叫
```

  環境需求
- JDK 21、Maven
- Node.js 與 npm
- MySQL







作者
Kevin
