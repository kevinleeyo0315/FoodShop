import { useEffect, useState } from 'react';
import { Link, Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import { api, clearAccessToken, refreshLogin } from './services/api';
import Login from './pages/Login';
import Register from './pages/Register';
import Products from './pages/Products';
import Cart from './pages/Cart';
import Orders from './pages/Orders';
import Profile from './pages/Profile';
import AdminLogin from './pages/AdminLogin';
import AdminOrders from './pages/AdminOrders';
import AdminProducts from './pages/AdminProducts';
import AdminUsers from './pages/AdminUsers';
import UserImport from './pages/UserImport';

/** 用途：管理登入狀態、上方選單、權限保護與全部前端路由。 */
export default function App() {
  const [user, setUser] = useState(null);
  const [cartCount, setCartCount] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();

  /** 用途：呼叫後端登出、清除 Access Token 並回到登入頁。 */
  async function logout() {
    setBusy(true); setError('');
    try { await api('/auth/logout', { method: 'POST' }); }
    catch (e) { setError(e.message); }
    finally {
      clearAccessToken();
      setUser(null);
      setBusy(false);
      navigate('/login');
    }
  }

  /** 用途：未登入時禁止進入一般會員頁面。 */
  function protect(page) {
    return user ? page : <Navigate to="/login" replace />;
  }

  /** 用途：不是 ADMIN 時禁止進入管理者頁面。 */
  function protectAdmin(page) {
    return user?.role === 'ADMIN' ? page : <Navigate to="/admin/login" replace />;
  }

  /** 用途：讀取購物車數量，顯示在導覽列圓形標章。 */
  async function refreshCartCount() {
    try {
      const cart = await api('/cart');
      setCartCount(Number(cart.count || 0));
    } catch {
      setCartCount(0);
    }
  }

  // 重新整理後，用 HttpOnly Refresh Token Cookie 換取新的短效 Access Token。
  useEffect(() => {
    refreshLogin().then(result => setUser(result.user)).catch(e => {
      if (e.status !== 401) setError(e.message);
    }).finally(() => setLoading(false));
  }, []);

  // 登入者改變時同步導覽列的購物車數量。
  useEffect(() => {
    if (user && user.role !== 'ADMIN') refreshCartCount();
    else setCartCount(0);
  }, [user]);

  if (loading) return <main className="page-shell"><p>確認登入狀態中…</p></main>;
  return <div className="app">
    <header className="topbar">
        <Link className="brand" to="/">餐桌點餐</Link>
        <nav>
          {user ? <>
            <Link to="/">商品</Link>
            {user.role !== 'ADMIN' && <Link to="/cart">購物車 <span className="badge">{cartCount}</span></Link>}
            {user.role !== 'ADMIN' && <Link to="/orders">訂單</Link>}
            {user.role !== 'ADMIN' && <Link to="/profile">會員資訊</Link>}
            {user.role !== 'ADMIN' && <Link to="/user/import">上傳註冊檔案</Link>}
            {user.role === 'ADMIN' && <Link to="/admin/orders">全部訂單管理</Link>}
            {user.role === 'ADMIN' && <Link to="/admin/products">商品管理</Link>}
            {user.role === 'ADMIN' && <Link to="/admin/users">會員匯入</Link>}
            <button className="link-button" disabled={busy} onClick={logout}>{user.name || user.username}・登出</button>
          </> : <>
            <Link to="/login">登入</Link>
            <Link to="/register">註冊</Link>
            <Link to="/file-register">上傳註冊檔案</Link>
            <Link to="/admin/login">管理者登入</Link>
          </>}
        </nav>
    </header>
    <main className="page-shell">
      {error && <p className="message" role="alert">{error}</p>}
      <Routes>
      <Route path="/login" element={<Login onLogin={setUser} />} />
      <Route path="/register" element={<Register />} />
      {/* 未登入可以直接進入的 TXT 上傳註冊頁。 */}
      <Route path="/file-register" element={<UserImport />} />
      <Route path="/" element={protect(<Products onCartChanged={refreshCartCount} />)} />
      <Route path="/cart" element={protect(<Cart onCartChanged={setCartCount} />)} />
      <Route path="/orders" element={protect(<Orders />)} />
      <Route path="/profile" element={protect(<Profile user={user} onUpdate={setUser} />)} />
      {/* 已登入一般使用者由上方「上傳註冊檔案」按鍵進入。 */}
      <Route path="/user/import" element={protect(<UserImport />)} />
      <Route path="/admin/login" element={<AdminLogin onLogin={setUser} />} />
      <Route path="/admin/orders" element={protectAdmin(<AdminOrders />)} />
      <Route path="/admin/products" element={protectAdmin(<AdminProducts />)} />
      <Route path="/admin/users" element={protectAdmin(<AdminUsers />)} />
      <Route path="*" element={<p>找不到頁面。<Link to="/">回首頁</Link></p>} />
      </Routes>
    </main>
  </div>;
}
