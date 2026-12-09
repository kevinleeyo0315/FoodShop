import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../services/api';

/** 用途：建立一般會員帳號，成功後回到登入頁。 */
export default function Register() {
  const [form, setForm] = useState({"username": "", "password": "", "name": "", "address": "", "phone": ""});
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();
  /** 用途：阻止表單重新整理，再以 JSON 呼叫註冊 API。 */
  async function submit(event) {
    event.preventDefault(); setError(''); setBusy(true);
    try {
      await api('/user/register', { method: 'POST', body: JSON.stringify(form) });
      navigate('/login', { state: { message: '註冊成功，請登入。' } });
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }
  return <section className="form-panel"><h2>一般表單註冊</h2>{error && <p className="message" role="alert">{error}</p>}
    <form className="form-grid" onSubmit={submit}>
      <label>帳號<input name="username" type="text" required value={form.username} onChange={e => setForm({ ...form, username: e.target.value })} /></label>
      <label>密碼<input name="password" type="password" required value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} /></label>
      <label>姓名<input name="name" type="text" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} /></label>
      <label>地址<input name="address" type="text" value={form.address} onChange={e => setForm({ ...form, address: e.target.value })} /></label>
      <label>電話<input name="phone" type="text" value={form.phone} onChange={e => setForm({ ...form, phone: e.target.value })} /></label>
      <button disabled={busy}>{busy ? '處理中…' : '註冊'}</button>
    </form>
  </section>;
}
