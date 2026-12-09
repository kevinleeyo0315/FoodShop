import { useState } from "react";
import { api } from "../services/api";

/**
 * TXT 會員匯入共用元件。
 * 使用者註冊頁傳 /user/register-file；管理者頁傳 /admin/users/import。
 * FormData 會讓瀏覽器以 multipart/form-data 上傳，不需要手動設定 Content-Type。
 */
export default function UserFileImport({ endpoint, title = "上傳註冊檔案" }) {
  const [file, setFile] = useState(null);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  /** 將 input 選到的 TXT 放入 FormData，再呼叫後端 UserImportService。 */
  async function upload(event) {
    event.preventDefault();
    if (!file) { setError("請選擇 TXT 檔案"); return; }
    setBusy(true); setMessage(""); setError("");
    const body = new FormData();
    body.append("file", file);
    try {
      const result = await api(endpoint, { method: "POST", body });
      setMessage(`${result.message}，共 ${result.count} 筆。`);
      event.currentTarget.reset(); setFile(null);
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  return <section className="import-panel">
    <h3>{title}</h3>
    {message && <p className="download-success" role="status">{message}</p>}
    {error && <p className="message" role="alert">{error}</p>}
    <form className="import-form" onSubmit={upload} encType="multipart/form-data">
      <input type="file" accept=".txt,text/plain" onChange={(e) => setFile(e.target.files?.[0] || null)} />
      <button disabled={busy} type="submit">{busy ? "匯入中…" : "上傳並註冊"}</button>
    </form>
  </section>;
}
