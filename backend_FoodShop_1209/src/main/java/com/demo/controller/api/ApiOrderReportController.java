package com.demo.controller.api;

import com.demo.entity.User;
import com.demo.service.OrderReportService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 用途：
 * 提供登入使用者「全部訂單明細」PDF 下載。
 * Blob：
 * GET /api/orders/pdf/blob
 * Base64：
 * GET /api/orders/pdf/base64
 */
@RestController
@RequestMapping("/api/orders/pdf")
public class ApiOrderReportController {

    @Autowired
    private OrderReportService orderReportService;

    /**
     * Blob／二進位 PDF 下載。
     */
    @GetMapping("/blob")
    public ResponseEntity<?> downloadAllByBlob(
            HttpSession session) {

        return download(
                session,
                false
        );
    }

    /**
     * Base64 JSON 下載。
     */
    @GetMapping("/base64")
    public ResponseEntity<?> downloadAllByBase64(
            HttpSession session) {

        return download(
                session,
                true
        );
    }

    /**
     * 兩種下載方式共用的處理方法。
     */
    private ResponseEntity<?> download(
            HttpSession session,
            boolean useBase64) {

        User user =
                (User) session.getAttribute(
                        "loginUser"
                );

        if (user == null) {
            return error(
                    401,
                    "請先登入再下載全部訂單"
            );
        }

        try {
            System.out.println(
                    "[全部訂單下載] 使用者："
                            + user.getUsername()
            );

            /*
             * PDF 資料只存在於本次 HTTP 回應，
             * 不放入 Session、static 或快取。
             */
            byte[] pdfBytes =
                    orderReportService
                            .generateAllOrdersPdf(
                                    user.getId()
                            );

            String filename =
                    "all-orders.pdf";

            if (useBase64) {
                System.out.println(
                        "[全部訂單下載] 使用 Base64 回傳"
                );

                String base64 =
                        Base64.getEncoder()
                                .encodeToString(
                                        pdfBytes
                                );

                Map<String, Object> result =
                        new LinkedHashMap<>();

                result.put(
                        "filename",
                        filename
                );

                result.put(
                        "contentType",
                        "application/pdf"
                );

                result.put(
                        "base64",
                        base64
                );

                /*
                 * Controller 執行完成後，
                 * pdfBytes 與 base64 不再被引用，
                 * 由 JVM 自動回收。
                 */
                return ResponseEntity.ok()
                        .cacheControl(
                                CacheControl.noStore()
                        )
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .body(result);
            }

            System.out.println(
                    "[全部訂單下載] 使用 Blob 回傳"
            );

            /*
             * Spring 將 byte[] 寫入 HTTP Response。
             * 不能在回應完成前清空 pdfBytes。
             */
            return ResponseEntity.ok()
                    .cacheControl(
                            CacheControl.noStore()
                    )
                    .contentType(
                            MediaType.APPLICATION_PDF
                    )
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition
                                    .attachment()
                                    .filename(filename)
                                    .build()
                                    .toString()
                    )
                    .contentLength(
                            pdfBytes.length
                    )
                    .body(pdfBytes);

        } catch (ResponseStatusException e) {
            return error(
                    e.getStatusCode().value(),
                    e.getReason()
            );

        } catch (Exception e) {
            System.err.println(
                    "[全部訂單 PDF 下載失敗] "
                            + e.getMessage()
            );

            e.printStackTrace(System.err);

            return error(
                    500,
                    "全部訂單 PDF 產生失敗，請稍後再試"
            );
        }
    }

    /**
     * 統一產生 JSON 錯誤回應。
     */
    private ResponseEntity<?> error(
            int status,
            String message) {

        return ResponseEntity
                .status(status)
                .cacheControl(
                        CacheControl.noStore()
                )
                .contentType(
                        MediaType.APPLICATION_JSON
                )
                .body(
                        Map.of(
                                "message",
                                message == null
                                        ? "下載失敗"
                                        : message
                        )
                );
    }
}