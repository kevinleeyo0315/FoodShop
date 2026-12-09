import UserFileImport from "../components/UserFileImport";

/** 管理者會員匯入頁；路由由 App.jsx 的 protectAdmin 保護。 */
export default function AdminUsers() {
  return <section>
    <h2>管理者－會員匯入</h2>
    <UserFileImport endpoint="/admin/users/import" title="管理者上傳 TXT 批次註冊會員" />
  </section>;
}
