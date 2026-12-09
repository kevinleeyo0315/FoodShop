package com.demo.dao;
import com.demo.entity.*;
import java.util.List;
public interface OrderDao {
    Long createOrder(Order order, List<CartItem> items);
    List<Order> findByUserId(Long userId);
    List<OrderItem> findItemsByOrderId(Long orderId);
}
