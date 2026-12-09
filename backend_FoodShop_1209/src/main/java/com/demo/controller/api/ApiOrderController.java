package com.demo.controller.api;

import com.demo.entity.CartItem;
import com.demo.entity.Order;
import com.demo.entity.User;
import com.demo.service.OrderService;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class ApiOrderController {

    private final OrderService orderService;

    public ApiOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<?> findMyOrders(HttpSession session) {

        User user =
                (User) session.getAttribute("loginUser");

        if (user == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "尚未登入"));
        }

        List<Order> orders =
                orderService.findByUserId(user.getId());

        return ResponseEntity.ok(orders);
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/checkout")
    // 功能：檢查登入與購物車，接著建立訂單。
    public ResponseEntity<?> checkout(HttpSession session) {

        User user =
                (User) session.getAttribute("loginUser");

        List<CartItem> cart =
                (List<CartItem>) session.getAttribute("cart");

        if (user == null) {
            return ResponseEntity.status(401)
                    .body(Map.of(
                            "message",
                            "請先登入再結帳"
                    ));
        }

        if (cart == null || cart.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "購物車是空的"
                    ));
        }

        Long orderId =
                orderService.createOrder(user.getId(), cart);

        session.removeAttribute("cart");

        return ResponseEntity.ok(Map.of(
                "orderId", orderId,
                "message", "訂單建立成功"
        ));
    }

    @GetMapping("/admin/all")
    // 功能：管理者查詢全部使用者的訂單。
    public ResponseEntity<?> findAllForAdmin(
            HttpSession session) {

        User user =
                (User) session.getAttribute("loginUser");

        if (user == null) {
            return ResponseEntity.status(401)
                    .body(Map.of(
                            "message",
                            "請先登入管理者帳號"
                    ));
        }

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.status(403)
                    .body(Map.of(
                            "message",
                            "只有管理者可以查詢全部訂單"
                    ));
        }

        List<Order> orders = orderService.findAll();

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    // 功能：查詢目前使用者指定的一筆訂單及訂單明細。
    public ResponseEntity<?> detail(
            @PathVariable Long id,
            HttpSession session) {

        User user =
                (User) session.getAttribute("loginUser");

        if (user == null) {
            return ResponseEntity.status(401)
                    .body(Map.of(
                            "message",
                            "尚未登入"
                    ));
        }

        Order order =
                orderService.findUserOrder(
                        id,
                        user.getId()
                );

        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "order", order,
                "items",
                orderService.findItemsByOrderId(id)
        ));
    }
}