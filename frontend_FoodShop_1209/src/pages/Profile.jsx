import { useState } from "react";
import { api } from "../services/api";

/** 用途：顯示並修改目前登入者的會員資料。 */
export default function Profile({ user, onUpdate }) {
  const [form, setForm] = useState({
    name: user?.name || "",
    address: user?.address || "",
    phone: user?.phone || "",
  });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  /** 用途：把表單資料送到後端，成功後更新畫面中的會員資料。 */
  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setMessage("");
    setError("");
    try {
      const saved = await api("/user/me", { method: "PUT", body: JSON.stringify(form) });
      onUpdate(saved);
      setMessage("會員資訊已更新。");
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  return <section className="form-panel">
    <h2>會員資訊</h2>
    {message && <p className="download-success" role="status">{message}</p>}
    {error && <p className="message" role="alert">{error}</p>}
    <form className="form-grid" onSubmit={submit}>
      <label>會員編號<input value={user.id} disabled /></label>
      <label>登入帳號<input value={user.username} disabled /></label>
      <label>姓名<input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></label>
      <label>地址<input value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} /></label>
      <label>電話<input value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} /></label>
      <label>權限<input value={user.role === "ADMIN" ? "管理者" : "一般會員"} disabled /></label>
      <button disabled={busy}>{busy ? "儲存中…" : "儲存會員資訊"}</button>
    </form>
  </section>;
}
