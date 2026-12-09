package com.demo.dao;

import com.demo.entity.OrderItem;
import java.util.*;


public interface OrderItemDao {
    List<OrderItem> findAll();
    Optional<OrderItem> findById(Long id);
    long count();
    
    List<OrderItem> findByOrderId(Long orderId);
    
    OrderItem save(OrderItem value);
    void saveAll(Iterable<OrderItem> values);
    void deleteById(Long id);
    void delete(OrderItem value);
}
