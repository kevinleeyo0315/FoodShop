package com.demo.controller;

import com.demo.entity.*;
import com.demo.service.OrderService;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService){
        this.orderService=orderService;
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/checkout")
    // 功能：將購物車內容建立成訂單。
    public String checkout(HttpSession s){
        User m=(User)s.getAttribute("loginUser");
        if(m==null)return "redirect:/user/login";
        List<CartItem> cart=(List<CartItem>)s.getAttribute("cart");
        if(cart==null||cart.isEmpty())return "redirect:/cart";
        BigDecimal total=cart.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO,BigDecimal::add);
        Order o=new Order();
        o.setUserId(m.getId());
        o.setTotalPrice(total);
        o.setStatus("已成立");
        Long id=orderService.createOrder(o,cart);
        s.removeAttribute("cart");
        return "redirect:/orders/"+id;
    }

    @GetMapping
    // 功能：執行「list」這個步驟並回傳處理結果。
    public String list(HttpSession s,Model model){
        User m=(User)s.getAttribute("loginUser");
        if(m==null)return "redirect:/user/login";

        List<Order> orders=orderService.findByUserId(m.getId());
        Map<Long,List<OrderItem>> orderItemsByOrderId=new LinkedHashMap<>();
        for(Order order:orders){
            orderItemsByOrderId.put(order.getId(),orderService.findItemsByOrderId(order.getId()));
        }

        model.addAttribute("orders",orders);
        model.addAttribute("orderItemsByOrderId",orderItemsByOrderId);
        return "order/list";
    }

    @GetMapping("/{id}")
    // 功能：執行「detail」這個步驟並回傳處理結果。
    public String detail(@PathVariable Long id,HttpSession s,Model model){
        User m=(User)s.getAttribute("loginUser");
        if(m==null)return "redirect:/user/login";
        Order order=orderService.findByUserId(m.getId()).stream().filter(o->o.getId().equals(id)).findFirst().orElse(null);
        if(order==null)return "redirect:/orders";
        model.addAttribute("order",order);
        model.addAttribute("items",orderService.findItemsByOrderId(id));
        return "order/detail";
    }
}
