import { Link } from 'react-router-dom';

// 顯示找不到頁面的 404 提示與返回首頁連結。
export default function NotFound() {
  return (
    <section className="panel empty">
      <h1>404</h1>
      <p>找不到這個頁面</p>
      <Link to="/">回首頁</Link>
    </section>
  );
}
