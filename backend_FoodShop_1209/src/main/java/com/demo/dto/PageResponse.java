package com.demo.dto;

import java.util.List;

/**
 * 後端分頁的統一回傳格式。
 * content 是本頁資料；page 從 1 開始；totalPages 是總頁數。
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    /** Controller 將 DAO 查到的本頁資料與總筆數交給此方法，計算總頁數。 */
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) 
    {
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }
}
