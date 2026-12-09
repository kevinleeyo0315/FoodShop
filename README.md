# FoodShop 餐飲訂購系統

以 React、Spring Boot 與 MySQL 建立的餐飲訂購練習專案，包含商品、購物車、會員登入、訂單與管理功能。

## 使用技術

- 前端：React、Vite、JavaScript
- 後端：Java 21、Spring Boot、JPA、MyBatis、JWT、BCrypt、JasperReports
- 資料庫與工具：MySQL、Maven、Docker

## 專案結構

- `backend_FoodShop_0915`：Spring Boot 後端
- `frontend_FoodShop_0915`：React 前端

## 第一次在自己的電腦執行

1. 安裝 JDK 21、Maven、Node.js 及 MySQL，並啟動 MySQL。
2. 在 `backend_FoodShop_0915` 資料夾內，複製 `application-local.properties.example`，將副本重新命名為 `application-local.properties`。注意不要保留 `.example` 副檔名。
3. 用 VS Code 開啟 `application-local.properties`，填入本機 MySQL 帳號、密碼及自己設定的管理者密碼並儲存。此檔已列入 `.gitignore`，不要上傳或分享。MySQL 空密碼請保留 `spring.datasource.password=` 空白。
4. 後端預設連線為本機 MySQL、資料庫 `company`。帳號需有建立資料庫權限；也可先自行建立 `company` 資料庫。
5. 在 VS Code 終端機進入後端資料夾執行：

   ```powershell
   cd backend_FoodShop_0915
   mvn spring-boot:run
   ```

   啟動時的工作目錄必須是後端資料夾，才能讀取本機設定檔。Eclipse 請在 Run Configurations 的 Arguments > Working directory 選擇後端專案資料夾。
6. 開啟另一個終端機，在專案最外層執行：

   ```powershell
   cd frontend_FoodShop_0915
   npm install
   npm run dev
   ```

7. 開啟 Vite 終端機顯示的網址（通常為 http://localhost:5173）。後端通常使用 http://localhost:8080。

### 管理者帳號

資料庫中沒有 `admin` 時，設定 `app.admin.password` 後，後端啟動會建立管理者：帳號為 `admin`，密碼為你自行設定的值。若不設定密碼，程式不會自動建立管理者。

如果資料庫已有 `admin`，本設定不會更改舊密碼；請使用原本密碼。完成初始化後，可從本機設定刪除 `app.admin.password`。

### 環境變數

也可以改由環境變數提供 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`APP_ADMIN_PASSWORD`。請勿將真實值寫入 GitHub。若有本機設定檔，請留意設定來源優先順序並避免重複設定同一項。

## 上傳 GitHub 前

- `.gitignore` 會排除本機設定、環境變數檔和編譯結果。請先確認 `application-local.properties` 未出現在 `git status` 的待提交清單。
- 檢查自己新增的檔案、圖片、資料庫資料及歷史版本是否包含個人資料、密碼或金鑰。忽略規則不會自動移除已被 Git 追蹤的檔案。
- 不要直接把原始 ZIP 一起上傳；請上傳解壓縮後的專案內容。
