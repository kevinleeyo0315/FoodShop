export const API_BASE =
  import.meta.env.VITE_API_BASE || "http://localhost:8080/api";

// Access Token 只存在目前分頁的 JavaScript 記憶體，不寫入 localStorage。
// 重新整理時使用 HttpOnly Refresh Token Cookie 換取新的 Access Token。
let accessToken = null;
let refreshPromise = null;

/** 用途：登入或 Refresh 成功時，把短效 Access Token 放入記憶體。 */
export function setAccessToken(token) {
  accessToken = token || null;
}

/** 用途：登出或 Refresh 失敗時清除 Access Token。 */
export function clearAccessToken() {
  accessToken = null;
}

/** 用途：取得目前記憶體中的 Access Token。 */
export function getAccessToken() {
  return accessToken;
}

/** 用途：組合 Content-Type 與 Authorization 請求標頭。 */
function headersFor(options = {}) {
  const headers = { ...(options.headers || {}) };
  if (options.body && !(options.body instanceof FormData)) {
    headers["Content-Type"] = headers["Content-Type"] || "application/json";
  }
  if (accessToken) headers.Authorization = `Bearer ${accessToken}`;
  return headers;
}

/** 用途：使用 Cookie 與 Token 發出 fetch，並統一處理斷線訊息。 */
async function fetchWithToken(url, options = {}) {
  try {
    return await fetch(url, {
      ...options,
      credentials: "include",
      headers: headersFor(options),
    });
  } catch {
    throw new Error("無法連線：請確認後端 8080 已啟動及 CORS 設定。");
  }
}

/** 用途：把後端文字轉成 JSON，HTTP 失敗時拋出容易顯示的錯誤。 */
async function parseJson(response) {
  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      throw new Error(`後端未回傳 JSON（HTTP ${response.status}），請檢查 API 網址。`);
    }
  }
  if (!response.ok) {
    const error = new Error(data?.message || `請求失敗（HTTP ${response.status}）`);
    error.status = response.status;
    throw error;
  }
  return data;
}

/** 使用 HttpOnly Cookie 中的 Refresh Token 輪替並取得新 Access Token。 */
export async function refreshLogin() {
  if (!refreshPromise) {
    refreshPromise = fetchWithToken(`${API_BASE}/auth/refresh`, { method: "POST" })
      .then(parseJson)
      .then((data) => {
        setAccessToken(data.accessToken);
        return data;
      })
      .catch((error) => {
        clearAccessToken();
        throw error;
      })
      .finally(() => { refreshPromise = null; });
  }
  return refreshPromise;
}

/** JSON API：Access Token 過期遇到 401 時，自動 refresh 一次後重送。 */
export async function api(path, options = {}, retry = true) {
  let response = await fetchWithToken(API_BASE + path, options);
  const isAuthApi = path.startsWith("/auth/");

  if (response.status === 401 && retry && !isAuthApi) {
    try {
      await refreshLogin();
      response = await fetchWithToken(API_BASE + path, options);
    } catch {
      // Refresh 失敗時保留原本的 401，交給畫面顯示。
    }
  }
  return parseJson(response);
}

/** Blob/PDF 等非 JSON 請求使用；同樣支援 401 自動 refresh。 */
export async function authorizedFetch(url, options = {}, retry = true) {
  let response = await fetchWithToken(url, options);
  if (response.status === 401 && retry && !url.includes("/auth/")) {
    try {
      await refreshLogin();
      response = await fetchWithToken(url, options);
    } catch {
      // 交由下載函式讀取原始錯誤回應。
    }
  }
  return response;
}
