package com.demo.controller.api;

import com.demo.entity.Order;
import com.demo.entity.User;
import com.demo.dto.PageResponse;
import com.demo.repository.UserRepository;
import com.demo.service.AdminOrderReportService;
import com.demo.service.OrderService;
import jakarta.servlet.http.HttpSession;
import net.sf.jasperreports.engine.JRException;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** 管理者登入、全部訂單查詢、明細與 PDF 下載。 */
@RestController
@RequestMapping("/api/admin")
public class ApiAdminController {
    private final UserRepository userRepository;
    private final OrderService orderService;
    private final AdminOrderReportService reportService;

    public ApiAdminController(UserRepository userRepository,
            OrderService orderService,
            AdminOrderReportService reportService) {
        this.userRepository = userRepository;
        this.orderService = orderService;
        this.reportService = reportService;
    }

    /**
     * 管理者訂單後端分頁入口。
     * 前端 loadOrders() 呼叫 /api/admin/orders?page=1&size=10&keyword=Kevin。
     * page 轉成 offset 後，依序帶到 OrderService → OrderDao → Mapper → XML。
     */
    @GetMapping("/orders")
    public ResponseEntity<?> orders(@RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String keyword,
            HttpSession session) {
        ResponseEntity<?> denied = requireAdmin(session);
        if (denied != null) return denied;
        page = Math.max(page, 1);
        size = Math.min(Math.max(size, 1), 100);
        keyword = keyword.trim();
        int offset = (page - 1) * size;
        List<Map<String, Object>> result = new ArrayList<>();
        for (Order order : orderService.findAdminPage(keyword, offset, size)) result.add(orderView(order));
        long total = orderService.countAdminPage(keyword);
        return ResponseEntity.ok(PageResponse.of(result, page, size, total));
    }

    @GetMapping("/orders/{id}")
    // 功能：執行「detail」這個步驟並回傳處理結果。
    public ResponseEntity<?> detail(@PathVariable Long id, HttpSession session) {
        ResponseEntity<?> denied = requireAdmin(session);
        if (denied != null) return denied;

        Order order = orderService.findById(id).orElse(null);
        if (order == null) return ResponseEntity.notFound().build();
        User customer = userRepository.findById(order.getUserId()).orElse(null);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("order", orderView(order));
        result.put("user", customer == null ? null : safeUser(customer));
        result.put("items", orderService.findItemsByOrderId(id));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/orders/pdf/{method}")
    // 功能：產生並下載檔案。
    public ResponseEntity<?> downloadPdf(@PathVariable String method, HttpSession session) {
        ResponseEntity<?> denied = requireAdmin(session);
        if (denied != null) return denied;
        if (!method.equals("blob") && !method.equals("base64")) {
            return ResponseEntity.badRequest().body(Map.of("message", "下載方式只接受 blob 或 base64"));
        }

        try {
            byte[] pdf = reportService.generateAllUsersOrdersPdf();
            String filename = "admin-all-orders.pdf";
            if (method.equals("base64")) {
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("filename", filename);
                result.put("contentType", "application/pdf");
                result.put("base64", Base64.getEncoder().encodeToString(pdf));
                return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(result);
            }
            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.attachment().filename(filename).build().toString())
                    .contentLength(pdf.length)
                    .body(pdf);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("message", Objects.toString(e.getReason(), "下載失敗")));
        } catch (JRException e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "全部訂單 PDF 產生失敗"));
        }
    }

    // 功能：執行「requireAdmin」這個步驟並回傳處理結果。
    private ResponseEntity<?> requireAdmin(HttpSession session) {
        User login = (User) session.getAttribute("loginUser");
        if (login == null) {
            return ResponseEntity.status(401).body(Map.of("message", "請先登入管理者帳號"));
        }
        User current = userRepository.findById(login.getId()).orElse(null);
        if (!isAdmin(current)) {
            return ResponseEntity.status(403).body(Map.of("message", "只有管理者可以使用此功能"));
        }
        return null;
    }

    // 功能：判斷條件是否成立。
    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    // 功能：執行「safeUser」這個步驟並回傳處理結果。
    private Map<String, Object> safeUser(User user) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("name", Objects.toString(user.getName(), ""));
        result.put("address", Objects.toString(user.getAddress(), ""));
        result.put("phone", Objects.toString(user.getPhone(), ""));
        result.put("role", Objects.toString(user.getRole(), "USER"));
        return result;
    }

    // 功能：執行「orderView」這個步驟並回傳處理結果。
    private Map<String, Object> orderView(Order order) {
        User customer = userRepository.findById(order.getUserId()).orElse(null);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", order.getId());
        result.put("userId", order.getUserId());
        result.put("username", customer == null ? "" : customer.getUsername());
        result.put("userName", customer == null ? "會員 #" + order.getUserId()
                : (customer.getName() == null || customer.getName().isBlank()
                        ? customer.getUsername() : customer.getName()));
        result.put("orderTime", order.getOrderTime());
        result.put("totalPrice", order.getTotalPrice());
        result.put("status", order.getStatus());
        return result;
    }
}
