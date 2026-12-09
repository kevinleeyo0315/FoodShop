餐飲訂購基礎前端

新增功能：會員資訊、管理者登入、全部訂單查詢與 PDF、商品搜尋與每頁 5 筆分頁。
管理者登入網址：http://localhost:5173/admin/login
管理者帳號 admin 的初始密碼請參考專案根目錄 README.md 自行設定；既有帳號不會被覆寫。

JWT 版本：
- Access Token 只保存在目前瀏覽器分頁的記憶體。
- Refresh Token 由後端設定成 HttpOnly Cookie，JavaScript 無法直接讀取。
- 重新整理頁面時呼叫 /api/auth/refresh，自動換取新的 Access Token。
- 受保護請求會自動加入 Authorization: Bearer <accessToken>。

開啟此資料夾，在終端機依序執行：
npm install
npm run dev

瀏覽 http://localhost:5173，後端需啟動於 http://localhost:8080。
使用 React + Vite；不使用圖片，採簡單黑白 CSS 與 table 排版。
註冊／登入 API 使用 /api/user。
詳細從零教學與完整程式請見隨附 PDF。

此版本對應 User 後端：Session 為 loginUser，訂單欄位為 userId／user_id。

本版本已完成 npm build；實際資料仍需連線到你的 MySQL `company` 資料庫測試。
