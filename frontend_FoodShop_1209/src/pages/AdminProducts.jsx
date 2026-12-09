import { useEffect, useMemo, useState } from "react";
import Pagination, { paginate } from "../components/Pagination";
import { API_BASE, api } from "../services/api";

const categories = ["義大利麵", "丼飯", "沙拉", "甜點", "飲料"];
const emptyForm = { category: "義大利麵", name: "", description: "", price: "", image: null };

/** 管理者商品管理：大型表單、卡片列表、圖片上傳與 CRUD。 */
export default function AdminProducts() {
  const [products, setProducts] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [keyword, setKeyword] = useState("");
  const [currentPage, setCurrentPage] = useState(1);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  async function load() {
    const data = await api("/admin/products");
    setProducts(Array.isArray(data) ? data : []);
  }
  useEffect(() => { load().catch((e) => setError(e.message)); }, []);
  const filtered = useMemo(() => {
    const q = keyword.trim().toLowerCase();
    return !q ? products : products.filter((p) =>
      [p.name, p.category, p.description].some((v) => String(v || "").toLowerCase().includes(q)));
  }, [products, keyword]);
  const pagination = paginate(filtered, currentPage);
  const change = (name, value) => setForm((old) => ({ ...old, [name]: value }));

  function edit(product) {
    setEditingId(product.id);
    setForm({ category: product.category, name: product.name, description: product.description || "",
      price: product.price, image: null });
    setError(""); setMessage(""); window.scrollTo({ top: 0, behavior: "smooth" });
  }
  function cancel() { setEditingId(null); setForm(emptyForm); }

  async function submit(event) {
    event.preventDefault(); setBusy(true); setError(""); setMessage("");
    const body = new FormData();
    Object.entries(form).forEach(([key, value]) => { if (value !== null) body.append(key, value); });
    try {
      await api(editingId ? `/admin/products/${editingId}` : "/admin/products",
        { method: editingId ? "PUT" : "POST", body });
      setMessage(editingId ? "商品修改成功。" : "商品新增成功。"); cancel(); await load();
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  async function remove(product) {
    if (!window.confirm(`確定刪除「${product.name}」嗎？`)) return;
    setBusy(true); setError(""); setMessage("");
    try { await api(`/admin/products/${product.id}`, { method: "DELETE" }); setMessage("商品已刪除。"); await load(); }
    catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }

  function imageUrl(path) {
    const backend = API_BASE.replace(/\/api\/?$/, "");
    const clean = String(path || "").replace(/^\//, "");
    return clean.startsWith("uploads/") ? `${backend}/${clean}` : `${backend}/images/${clean}`;
  }

  return <section className="admin-products-page">
    <h2>商品管理</h2>
    <input className="admin-product-search" type="search" value={keyword} placeholder="搜尋名稱、類別、敘述"
      onChange={(e) => { setKeyword(e.target.value); setCurrentPage(1); }} />
    {error && <p className="message" role="alert">{error}</p>}
    {message && <p className="download-success">{message}</p>}
    <form className="admin-product-form" onSubmit={submit} encType="multipart/form-data">
      <h3>{editingId ? `修改商品 #${editingId}` : "新增商品"}</h3>
      <div className="admin-form-three">
        <label>商品類別<select value={form.category} onChange={(e) => change("category", e.target.value)}>
          {categories.map((item) => <option key={item}>{item}</option>)}</select></label>
        <label>商品名稱<input required value={form.name} onChange={(e) => change("name", e.target.value)} /></label>
        <label>價格（NT$）<input required min="0" step="0.01" type="number" value={form.price}
          onChange={(e) => change("price", e.target.value)} /></label>
      </div>
      <label>商品敘述<textarea rows="4" value={form.description} onChange={(e) => change("description", e.target.value)} /></label>
      <label>商品圖片（JPG／PNG／WEBP／GIF，最大 5MB）<input type="file"
        accept="image/jpeg,image/png,image/webp,image/gif" onChange={(e) => change("image", e.target.files?.[0] || null)} /></label>
      <div className="actions"><button disabled={busy} type="submit">{editingId ? "儲存修改" : "新增商品"}</button>
        {editingId && <button disabled={busy} type="button" onClick={cancel}>取消修改</button>}</div>
    </form>
    <p>共 {filtered.length} 項商品</p>
    <Pagination currentPage={pagination.currentPage} totalPages={pagination.totalPages}
      onPageChange={setCurrentPage} ariaLabel="管理商品分頁" />
    <div className="admin-product-grid">{pagination.pageItems.map((product) => <article className="admin-product-card" key={product.id}>
      <img src={imageUrl(product.image)} alt={product.name} />
      <div className="admin-product-card-body"><span>{product.category}　#{product.id}</span><h3>{product.name}</h3>
        <p>{product.description}</p><strong>NT$ {Number(product.price).toFixed(0)}</strong>
        <div className="actions"><button disabled={busy} onClick={() => edit(product)}>修改</button>
          <button disabled={busy} onClick={() => remove(product)}>刪除</button></div></div>
    </article>)}</div>
  </section>;
}
