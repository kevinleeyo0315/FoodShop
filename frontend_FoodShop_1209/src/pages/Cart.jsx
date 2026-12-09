import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../services/api';

/** 用途：顯示購物車、修改數量、刪除商品與結帳。 */
export default function Cart({ onCartChanged }) {
  const [cart, setCart] = useState({ items: [], count: 0, total: 0 });
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  /** 用途：修改數量或刪除商品，再使用後端回傳值更新購物車。 */
  async function change(id, quantity, remove = false) {
    setBusy(true); setError('');
    try {
      const path = remove ? `/cart/${id}` : `/cart/${id}?quantity=${quantity}`;
      const updatedCart = await api(path, { method: remove ? 'DELETE' : 'PUT' });
      setCart(updatedCart);
      onCartChanged?.(Number(updatedCart.count || 0));
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  /** 用途：建立訂單，成功後前往我的訂單頁。 */
  async function checkout() {
    setBusy(true); setError('');
    try {
      const result = await api('/orders/checkout', { method: 'POST' });
      setCart({ items: [], count: 0, total: 0 });
      onCartChanged?.(0);
      navigate('/orders', { state: { created: result.orderId } });
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  // 用途：第一次進入頁面時讀取後端購物車。
  useEffect(() => {
    api('/cart').then((currentCart) => {
      setCart(currentCart);
      onCartChanged?.(Number(currentCart.count || 0));
    }).catch(e => setError(e.message)).finally(() => setLoading(false));
  }, []);
  return <section><h2>購物車</h2>
    {error && <p className="message" role="alert">{error}</p>}
    {loading ? <p>載入中…</p> : cart.items.length === 0 ? <p>購物車是空的。</p> : <>
      <div className="table-wrapper">
        <table>
          <thead>
            <tr>
              <th scope="col">商品名稱</th>
              <th scope="col">單價</th>
              <th scope="col">數量</th>
              <th scope="col">小計</th>
              <th scope="col">調整</th>
            </tr>
          </thead>
          <tbody>
            {cart.items.map(({product, quantity, subtotal}) => <tr key={product.id}>
              <td>{product.name}</td>
              <td className="number">NT$ {product.price}</td>
              <td className="number">{quantity}</td>
              <td className="number">NT$ {subtotal}</td>
              <td className="actions">
                <button disabled={busy} onClick={() => change(product.id, quantity - 1)}>-1</button>
                <button disabled={busy} onClick={() => change(product.id, quantity + 1)}>+1</button>
                <button disabled={busy} onClick={() => change(product.id, 0, true)}>刪除</button>
              </td>
            </tr>)}
          </tbody>
          <tfoot>
            <tr>
              <th colSpan="2" scope="row">合計</th>
              <td className="number">{cart.count} 份</td>
              <td className="number">NT$ {cart.total}</td>
              <td></td>
            </tr>
          </tfoot>
        </table>
      </div>
      <div className="page-actions">
        <button disabled={busy} onClick={checkout}>{busy ? '處理中…' : '確認結帳'}</button>
      </div>
    </>}
  </section>;
}
