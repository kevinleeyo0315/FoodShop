import UserFileImport from "../components/UserFileImport";

/**
 * 一般使用者與未登入訪客使用的 TXT 註冊頁。
 * 後端 /api/user/register-file 不要求 JWT，但仍會執行全部格式與重複檢查。
 */
export default function UserImport() {
  return <section>
    <h2>上傳註冊檔案</h2>
    <UserFileImport endpoint="/user/register-file" title="選擇 TXT 檔案" />
  </section>;
}
