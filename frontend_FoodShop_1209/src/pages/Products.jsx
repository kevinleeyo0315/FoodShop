import { useEffect, useMemo, useState } from "react";
import Pagination, { PAGE_SIZE, paginate } from "../components/Pagination";
import { API_BASE, api } from "../services/api";

const categories = ["全部", "義大利麵", "丼飯", "沙拉", "甜點", "飲料"];

/** 用途：顯示商品、搜尋、分類、分頁與加入購物車。 */
export default function Products({ onCartChanged }) {
  const [products, setProducts] = useState([]);
  const [category, setCategory] = useState("");
  const [keyword, setKeyword] = useState("");
  const [currentPage, setCurrentPage] = useState(1);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  /** 用途：切換商品頁碼，搜尋或分類改變時也可回到第 1 頁。 */
  function changePage(page) {
    setCurrentPage(page);
  }

 
  async function add(id) {
    setBusy(true);
    setError("");
    setMessage("");
    try {
      await api(`/cart/add/${id}?quantity=1`, { method: "POST" });
      await onCartChanged?.();
      setMessage("已加入購物車，可繼續選購。");
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  
  /**
   * 使用者商品仍採前端分頁：依分類向 ApiProductController 查到完整商品陣列。
   * 搜尋由下方 filteredProducts 在瀏覽器完成，不會把 keyword 傳到後端。
   */
  useEffect(() => {
    let active = true;
    setLoading(true);
    setError("");
    setCurrentPage(1);
    api("/products?category=" + encodeURIComponent(category))
      .then((data) => { if (active) setProducts(Array.isArray(data) ? data : []); })
      .catch((e) => { if (active) setError(e.message); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [category]);

  
  /** 前端搜尋：對已下載的 products 陣列做 filter，不會呼叫 Controller。 */
  const filteredProducts = useMemo(() => {
    const query = keyword.trim().toLowerCase();
    if (!query) return products;
    return products.filter((product) =>
      [product.name, product.description, product.category]
        .some((value) => String(value || "").toLowerCase().includes(query)),
    );
  }, [products, keyword]);

  // 分頁核心：取得目前頁碼、總頁數、顯示範圍與本頁資料。
  const pagination = paginate(filteredProducts, currentPage);

  return <section className="products-page">
    <section className="hero">
      <p>歡迎光臨</p>
      <h1>今天想吃什麼呢？</h1>
    </section>

    <div className="product-tools">
      <div className="category-tabs">
        {categories.map((item) => (
          <button key={item} className={(item === "全部" ? "" : item) === category ? "active" : ""}
            onClick={() => setCategory(item === "全部" ? "" : item)}>{item}</button>
        ))}
      </div>
      <label className="product-search">搜尋
        <input
          type="search"
          value={keyword}
          placeholder="輸入名稱、說明或類別"
          onChange={(event) => { setKeyword(event.target.value); changePage(1); }}
        />
      </label>
    </div>

    {message && <p className="message" role="status">{message}</p>}
    {error && <p className="message" role="alert">{error}</p>}
    {loading ? <p>載入中…</p> : !error && (
      filteredProducts.length === 0 ? <p>找不到符合條件的商品。</p> : <>
        <p className="page-summary">
          共 {filteredProducts.length} 筆商品，目前顯示第 {pagination.start}～{pagination.end} 筆，每頁 {PAGE_SIZE} 筆
        </p>
        <Pagination
          currentPage={pagination.currentPage}
          totalPages={pagination.totalPages}
          onPageChange={changePage}
          ariaLabel="商品分頁"
        />
        <div className="product-grid">
          {pagination.pageItems.map((product) => {
            const backendBase = API_BASE.replace(/\/api\/?$/, "");
            const imagePath = String(product.image || "").replace(/^\//, "");
            const imageUrl = imagePath.startsWith("uploads/")
              ? `${backendBase}/${imagePath}`
              : `${backendBase}/images/${imagePath}`;
            return <article className="product-card" key={product.id}>
              <img src={imageUrl} alt={product.name}
                onError={(event) => { event.currentTarget.style.visibility = "hidden"; }} />
              <div className="product-body">
                <span className="category-pill">{product.category}</span>
                <h3>{product.name}</h3>
                <p>{product.description}</p>
                <div className="product-footer">
                  <strong>NT$ {Number(product.price).toFixed(0)}</strong>
                  <button disabled={busy} onClick={() => add(product.id)}>加入購物車</button>
                </div>
              </div>
            </article>;
          })}
        </div>
      </>
    )}
  </section>;
}
