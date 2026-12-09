package com.demo.controller.api;

import com.demo.entity.CartItem;
import com.demo.entity.Product;
import com.demo.repository.ProductRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/cart")
public class ApiCartController {
    private final ProductRepository productRepository;
    public ApiCartController(ProductRepository productRepository){ this.productRepository = productRepository; }

    @SuppressWarnings("unchecked")
    // 功能：執行「cart」這個步驟並回傳處理結果。
    private List<CartItem> cart(HttpSession session){
        Object value = session.getAttribute("cart");
        if(value == null){
            List<CartItem> cart = new ArrayList<>();
            session.setAttribute("cart", cart);
            return cart;
        }
        return (List<CartItem>) value;
    }

    // 功能：執行「response」這個步驟並回傳處理結果。
    private Map<String,Object> response(HttpSession session){
        List<CartItem> items = cart(session);
        int count = items.stream().mapToInt(CartItem::getQuantity).sum();
        BigDecimal total = items.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of("items", items, "count", count, "total", total);
    }

    @GetMapping
    // 功能：執行「view」這個步驟並回傳處理結果。
    public Map<String,Object> view(HttpSession session){ return response(session); }

    @PostMapping("/add/{id}")
    // 功能：新增資料或加入購物車。
    public ResponseEntity<?> add(@PathVariable Long id, @RequestParam(defaultValue = "1") int quantity, HttpSession session){
        Product product = productRepository.findById(id).orElse(null);
        if(product == null) return ResponseEntity.notFound().build();
        List<CartItem> items = cart(session);
        int safeQuantity = Math.max(1, quantity);
        CartItem found = items.stream().filter(x -> x.getProduct().getId().equals(id)).findFirst().orElse(null);
        if(found == null) items.add(new CartItem(product, safeQuantity));
        else found.setQuantity(found.getQuantity() + safeQuantity);
        // REST API 只回傳 JSON，不 redirect 到 /cart，因此 React 畫面留在商品頁。
        return ResponseEntity.ok(response(session));
    }

    @PutMapping("/{id}")
    // 功能：更新既有資料。
    public Map<String,Object> update(@PathVariable Long id, @RequestParam int quantity, HttpSession session){
        List<CartItem> items = cart(session);
        if(quantity <= 0) items.removeIf(x -> x.getProduct().getId().equals(id));
        else items.stream().filter(x -> x.getProduct().getId().equals(id)).findFirst().ifPresent(x -> x.setQuantity(quantity));
        return response(session);
    }

    @DeleteMapping("/{id}")
    // 功能：移除指定資料。
    public Map<String,Object> remove(@PathVariable Long id, HttpSession session){
        cart(session).removeIf(x -> x.getProduct().getId().equals(id));
        return response(session);
    }
}
