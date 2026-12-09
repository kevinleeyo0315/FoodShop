import { useEffect, useState } from 'react';
import ProductCard from '../components/ProductCard';
import { api } from '../services/api';

const categories = ['全部', '義大利麵', '丼飯', '沙拉', '甜點', '飲料'];

/** 用途：舊版卡片式商品首頁；目前 App.jsx 實際使用 Products.jsx。 */
export default function Home({ onCartChanged }) {
  const [products, setProducts] = useState([]);
  const [category, setCategory] = useState('全部');
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');

  useEffect(() => {
    /** 用途：依目前分類向後端載入商品。 */
    const load = async () => {
      setLoading(true);
      const query = category === '全部' ? '' : `?category=${encodeURIComponent(category)}`;
      try { 
        setProducts(await api(`/products${query}`));
      }finally { setLoading(false); }
    };
    load();
  }, [category]);

  /** 用途：商品加入購物車後更新數量並短暫顯示提示。 */
  const handleCartChanged = (count) => {
    onCartChanged(count);
    setMessage('已加入購物車，可繼續選購');
    window.setTimeout(() => setMessage(''), 1500);
  };

  return (
    <>
      <section className="hero"><p>歡迎光臨</p><h1>今天想吃什麼呢？</h1><span></span></section>
      <div className="category-tabs">{categories.map(c => <button key={c} className={category===c?'active':''} onClick={() => setCategory(c)}>{c}</button>)}</div>
      {message && <div className="toast">✓ {message}</div>}
      {loading ? <p>商品載入中...</p> : <section className="product-grid">{products.map(p => <ProductCard key={p.id} product={p} onCartChanged={handleCartChanged} />)}</section>}
    </>
  );
}
