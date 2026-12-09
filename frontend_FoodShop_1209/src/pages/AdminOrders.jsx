import { useEffect, useState } from "react";
import Pagination from "../components/Pagination";
import { api } from "../services/api";
import { downloadAdminOrdersPdf } from "../services/orderDownloads";

/** 用途：讓管理者查看全部會員訂單、分頁、明細與 PDF。 */
export default function AdminOrders() {
  const [orders, setOrders] = useState([]);
  const [detail, setDetail] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [keywordInput, setKeywordInput] = useState("");
  const [keyword, setKeyword] = useState("");
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [downloading, setDownloading] = useState(null);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  /**
   * 管理者使用後端分頁：把 page、size、keyword 傳給 ApiAdminController.orders()。
   * 後端再走 OrderService → OrderDaoMyBatisImpl → Mapper → XML LIMIT/OFFSET。
   */
  useEffect(() => {
    setLoading(true);
    api(`/admin/orders?page=${currentPage}&size=10&keyword=${encodeURIComponent(keyword)}`)
      .then((data) => {
        setOrders(Array.isArray(data.content) ? data.content : []);
        setTotalPages(Number(data.totalPages || 0));
        setTotalElements(Number(data.totalElements || 0));
      })
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, [currentPage, keyword]);

  
  /** 用途：切換管理者訂單頁碼，並關閉上一頁的明細。 */
  function changePage(page) {
    setCurrentPage(page);
    setDetail(null);
  }

  /** 按下搜尋後回第 1 頁；keyword 改變會觸發上方 useEffect 重新查後端。 */
  function search(event) {
    event.preventDefault();
    setCurrentPage(1);
    setKeyword(keywordInput.trim());
    setDetail(null);
  }

  /** 用途：依訂單編號向後端查詢任一會員的訂單明細。 */
  async function show(id) {
    setBusy(true);
    setError("");
    setDetail(null);
    try {
      setDetail(await api(`/admin/orders/${id}`));
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  /** 用途：選擇 Blob 或 Base64 方式下載全部會員訂單 PDF。 */
  async function download(method) {
    if (downloading) return;
    setDownloading(method);
    setError("");
    setMessage("");
    try {
      await downloadAdminOrdersPdf(method);
      setMessage("全部會員訂單 PDF 已開始下載。");
    } catch (e) {
      setError(e.message);
    } finally {
      setDownloading(null);
    }
  }

  return <section>
    <h2>管理者－全部訂單明細</h2>
    <form className="filter-bar" onSubmit={search}>
      <label>搜尋訂單<input value={keywordInput} onChange={(e) => setKeywordInput(e.target.value)}
        placeholder="訂單編號、會員、狀態" /></label>
      <button type="submit">搜尋</button>
    </form>
    {error && <p className="message" role="alert">{error}</p>}
    {message && <p className="download-success" role="status">{message}</p>}

    {orders.length > 0 && <div className="pdf-actions">
      <button disabled={downloading !== null} onClick={() => download("blob")}>
        {downloading === "blob" ? "PDF 產生中…" : "下載全部訂單 PDF（Blob）"}
      </button>
      <button disabled={downloading !== null} onClick={() => download("base64")}>
        {downloading === "base64" ? "PDF 產生中…" : "下載全部訂單 PDF（Base64）"}
      </button>
    </div>}

    {loading ? <p>載入中…</p> : orders.length === 0 && !error ? <p>目前沒有訂單。</p> : <>
      <p className="page-summary">
        共 {totalElements} 筆訂單，目前是第 {currentPage}／{Math.max(totalPages, 1)} 頁，每頁 10 筆
      </p>
      <Pagination currentPage={currentPage} totalPages={totalPages}
        onPageChange={changePage} ariaLabel="管理者訂單分頁" />
      <div className="table-wrapper"><table>
        <thead><tr>
          <th>訂單編號</th><th>會員編號</th><th>會員名稱</th><th>登入帳號</th>
          <th>下單時間</th><th>總金額</th><th>狀態</th><th>操作</th>
        </tr></thead>
        <tbody>{orders.map((order) => <tr key={order.id}>
          <td>{order.id}</td><td>{order.userId}</td><td>{order.userName}</td><td>{order.username}</td>
          <td>{order.orderTime}</td><td className="number">NT$ {order.totalPrice}</td><td>{order.status}</td>
          <td><button disabled={busy} onClick={() => show(order.id)}>查看明細</button></td>
        </tr>)}</tbody>
      </table></div>
    </>}

    {busy && <p>載入明細中…</p>}
    {detail && <section className="detail-section">
      <h3>訂單 {detail.order.id}－{detail.order.userName}</h3>
      <div className="table-wrapper"><table>
        <thead><tr><th>商品名稱</th><th>單價</th><th>數量</th><th>小計</th></tr></thead>
        <tbody>{(detail.items || []).map((item) => <tr key={item.id}>
          <td>{item.productName}</td><td className="number">NT$ {item.productPrice}</td>
          <td className="number">{item.quantity}</td><td className="number">NT$ {item.subtotal}</td>
        </tr>)}</tbody>
      </table></div>
      <div className="page-actions"><button onClick={() => setDetail(null)}>關閉明細</button></div>
    </section>}
  </section>;
}
