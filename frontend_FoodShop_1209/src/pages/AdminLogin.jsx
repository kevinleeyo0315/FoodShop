import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { api, setAccessToken } from "../services/api";

/** 用途：送出管理者帳密，成功後進入全部訂單管理頁。 */
export default function AdminLogin({ onLogin }) {
  const [form, setForm] = useState({ username: "", password: "" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();

  /** 用途：阻止表單重新整理，以 JSON 呼叫管理者登入 API。 */
  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      const result = await api("/auth/admin/login", { method: "POST", body: JSON.stringify(form) });
      setAccessToken(result.accessToken);
      onLogin(result.user);
      navigate("/admin/orders");
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  return <section className="form-panel">
    <h2>管理者登入</h2>
    {error && <p className="message" role="alert">{error}</p>}
    <form className="form-grid" onSubmit={submit}>
      <label>管理帳號<input required value={form.username}
        onChange={(e) => setForm({ ...form, username: e.target.value })} /></label>
      <label>管理密碼<input required type="password" value={form.password}
        onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
      <button disabled={busy}>{busy ? "驗證中…" : "管理者登入"}</button>
    </form>
  </section>;
}
