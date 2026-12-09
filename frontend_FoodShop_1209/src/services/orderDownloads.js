import { API_BASE, authorizedFetch } from "./api";

/** 用途：建立暫時下載網址並觸發瀏覽器儲存 PDF。 */
function savePdf(blob, filename) {
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement("a");

  link.href = url;
  link.download = filename;

  document.body.appendChild(link);
  link.click();
  link.remove();

  window.setTimeout(() => {
    window.URL.revokeObjectURL(url);
  }, 1000);
}

/** 用途：讀取後端的 PDF 下載錯誤訊息。 */
async function readError(response) {
  try {
    const data = await response.json();
    return data?.message || `下載失敗，HTTP ${response.status}`;
  } catch {
    return `下載失敗，HTTP ${response.status}`;
  }
}

/** 用途：向後端取得 Blob 或 Base64 PDF，驗證後交給 savePdf 下載。 */
export async function downloadOrdersPdf(
  method = "blob",
  endpoint = "/orders/pdf",
  fallbackFilename = "all-orders.pdf",
) {
  const response = await authorizedFetch(`${API_BASE}${endpoint}/${method}`, {
    method: "GET",
    credentials: "include",
    headers: {
      Accept:
        method === "blob"
          ? "application/pdf, application/json"
          : "application/json",
    },
  });

  if (!response.ok) {
    throw new Error(await readError(response));
  }

  let pdfBlob;
  let filename = fallbackFilename;

  if (method === "blob") {
    pdfBlob = await response.blob();
  } else {
    const data = await response.json();

    if (!data?.base64) {
      throw new Error("後端沒有回傳 Base64 PDF");
    }

    const binary = window.atob(data.base64);

    // 功能：執行「bytes」這個步驟並回傳處理結果。
    const bytes = Uint8Array.from(binary, (character) =>
      character.charCodeAt(0),
    );

    pdfBlob = new Blob([bytes], { type: "application/pdf" });
    filename = data.filename || fallbackFilename;
  }

  const signature = await pdfBlob.slice(0, 5).text();

  if (pdfBlob.size === 0 || signature !== "%PDF-") {
    throw new Error("後端回傳的內容不是有效 PDF");
  }

  savePdf(pdfBlob, filename);
}

/** 用途：下載目前登入會員的全部訂單 PDF。 */
export function downloadAllOrdersPdf(method = "blob") {
  return downloadOrdersPdf(method, "/orders/pdf", "all-orders.pdf");
}

/** 用途：下載管理者可查看的全部會員訂單 PDF。 */
export function downloadAdminOrdersPdf(method = "blob") {
  return downloadOrdersPdf(method, "/admin/orders/pdf", "admin-all-orders.pdf");
}
