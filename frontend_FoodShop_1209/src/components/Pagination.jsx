
export const PAGE_SIZE = 10;

/**
 * 使用者前端分頁的核心方法。
 * Orders.jsx／Products.jsx 先從後端取得全部資料，再把陣列與頁碼帶進來。
 * 此方法不會再呼叫後端；最後用 slice(startIndex, startIndex + PAGE_SIZE)
 * 從完整陣列切出畫面目前要顯示的 10 筆。
 */
export function paginate(items, page) {
  const safeItems = Array.isArray(items) ? items : [];
  const totalPages = Math.ceil(safeItems.length / PAGE_SIZE);
  const currentPage = Math.min(Math.max(1, page), Math.max(1, totalPages));
  const startIndex = (currentPage - 1) * PAGE_SIZE;

  return {
    currentPage,
    totalPages,
    start: safeItems.length === 0 ? 0 : startIndex + 1,
    end: Math.min(startIndex + PAGE_SIZE, safeItems.length),
    pageItems: safeItems.slice(startIndex, startIndex + PAGE_SIZE),
  };
}


/**
 * 共用頁碼按鈕。
 * 使用者頁：onPageChange 只改 React 頁碼，再由 paginate() 切陣列。
 * 管理者頁：onPageChange 改頁碼後，useEffect 會把新頁碼傳給後端查詢。
 */
export default function Pagination({ currentPage, totalPages, onPageChange, ariaLabel = "分頁" }) {
  if (totalPages <= 1) return null;

 
  const pages = Array.from({ length: totalPages }, (_, index) => index + 1);

  return <nav className="order-pagination" aria-label={ariaLabel}>
    <button type="button" disabled={currentPage === 1}
      onClick={() => onPageChange(currentPage - 1)}>上一頁</button>

    {pages.map((page) => <button key={page} type="button"
      className={page === currentPage ? "active" : ""}
      aria-current={page === currentPage ? "page" : undefined}
      onClick={() => onPageChange(page)}>{page}</button>)}

    <button type="button" disabled={currentPage === totalPages}
      onClick={() => onPageChange(currentPage + 1)}>下一頁</button>
    <span>第 {currentPage}／{totalPages} 頁</span>
  </nav>;
}
