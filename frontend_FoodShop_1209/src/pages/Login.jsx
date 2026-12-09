import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { api, setAccessToken } from '../services/api';

/** 用途：一般會員登入並保存後端回傳的 Access Token。 */
export default function Login({ onLogin }) {
  const [form, setForm] = useState({"username": "", "password": ""});
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();
  const location = useLocation();
  /** 用途：阻止表單重新整理，再以 JSON 呼叫一般登入 API。 */
  async function submit(event) {
    event.preventDefault(); setError(''); setBusy(true);
    try {
      const result = await api('/auth/login', { method: 'POST', body: JSON.stringify(form) });
      setAccessToken(result.accessToken);
      onLogin(result.user); navigate('/');
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }
  return <section className="form-panel"><h2>登入</h2>{location.state?.message && <p className="message">{location.state.message}</p>}{error && <p className="message" role="alert">{error}</p>}
    <form className="form-grid" onSubmit={submit}>
      <label>帳號<input name="username" type="text" required value={form.username} onChange={e => setForm({ ...form, username: e.target.value })} /></label>
      <label>密碼<input name="password" type="password" required value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} /></label>
      <button disabled={busy}>{busy ? '處理中…' : '登入'}</button>
    </form>
  </section>;
}
