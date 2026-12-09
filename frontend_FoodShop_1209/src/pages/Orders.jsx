import { Fragment, useEffect, useState } from "react";
import { useLocation } from "react-router-dom";
import Pagination, { PAGE_SIZE, paginate } from "../components/Pagination";
import { api } from "../services/api";
import { downloadAllOrdersPdf } from "../services/orderDownloads";

/** 我的訂單：明細直接在被點選的訂單下一列展開。 */
export default function Orders() {
  const [orders, setOrders] = useState([]);
  const [details, setDetails] = useState({});
  const [openOrderId, setOpenOrderId] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [loading, setLoading] = useState(true);
  const [loadingId, setLoadingId] = useState(null);
  const [downloading, setDownloading] = useState(null);
  const [error, setError] = useState("");
  const [downloadMessage, setDownloadMessage] = useState("");
  const location = useLocation();

  useEffect(() => {
    api("/orders").then((data) => setOrders(Array.isArray(data) ? data : []))
      .catch((e) => setError(e.message || "訂單讀取失敗")).finally(() => setLoading(false));
  }, []);
  const pagination = paginate(orders, currentPage);

  function changePage(page) {
    setCurrentPage(page); setOpenOrderId(null);
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function toggleDetail(id) {
    setError("");
    if (openOrderId === id) { setOpenOrderId(null); return; }
    setOpenOrderId(id);
    if (details[id]) return;
    setLoadingId(id);
    try {
      const data = await api(`/orders/${id}`);
      setDetails((old) => ({ ...old, [id]: data }));
    } catch (e) {
      setError(e.message || "訂單明細讀取失敗"); setOpenOrderId(null);
    } finally { setLoadingId(null); }
  }

  async function downloadPdf(method) {
    if (downloading) return;
    setDownloading(method); setError(""); setDownloadMessage("");
    try { await downloadAllOrdersPdf(method); setDownloadMessage("PDF 已開始下載。"); }
    catch (e) { setError(e.message || "PDF 下載失敗"); }
    finally { setDownloading(null); }
  }

  return <section>
    <h2>我的訂單</h2>
    {location.state?.created && <p className="message">訂單 {location.state.created} 建立成功。</p>}
    {error && <p className="message" role="alert">{error}</p>}
    {downloadMessage && <p className="download-success">{downloadMessage}</p>}
    {orders.length > 0 && <div className="pdf-actions">
      <button disabled={downloading !== null} onClick={() => downloadPdf("blob")}>下載全部訂單 PDF（Blob）</button>
      <button disabled={downloading !== null} onClick={() => downloadPdf("base64")}>下載全部訂單 PDF（Base64）</button>
    </div>}
    {loading ? <p>載入中…</p> : orders.length === 0 && !error ? <p>尚無訂單。</p> : <>
      <p className="page-summary">共 {orders.length} 筆訂單，目前顯示第 {pagination.start}～{pagination.end} 筆，每頁 {PAGE_SIZE} 筆</p>
      <Pagination currentPage={pagination.currentPage} totalPages={pagination.totalPages}
        onPageChange={changePage} ariaLabel="我的訂單分頁" />
      <div className="table-wrapper"><table className="orders-table">
        <thead><tr><th>訂單編號</th><th>下單時間</th><th>總金額</th><th>狀態</th><th>操作</th></tr></thead>
        <tbody>{pagination.pageItems.map((order) => {
          const opened = openOrderId === order.id;
          const detail = details[order.id];
          return <Fragment key={order.id}>
            <tr><td>{order.id}</td><td>{order.orderTime}</td><td className="number">NT$ {order.totalPrice}</td>
              <td>{order.status}</td><td><button onClick={() => toggleDetail(order.id)}>
                {opened ? "收起 ▲" : "展開 ▼"}</button></td></tr>
            {opened && <tr className="inline-detail-row"><td colSpan="5">
              {loadingId === order.id ? <p>載入明細中…</p> : detail && <div className="inline-order-detail">
                <table><thead><tr><th>商品</th><th>單價</th><th>數量</th><th>小計</th></tr></thead>
                  <tbody>{(detail.items || []).map((item) => <tr key={item.id}><td><strong>{item.productName}</strong></td>
                    <td>NT$ {item.productPrice}</td><td>× {item.quantity}</td><td>NT$ {item.subtotal}</td></tr>)}</tbody>
                </table><p className="order-total">訂單總計　<strong>NT$ {order.totalPrice}</strong></p>
              </div>}
            </td></tr>}
          </Fragment>;
        })}</tbody>
      </table></div>
    </>}
  </section>;
}
