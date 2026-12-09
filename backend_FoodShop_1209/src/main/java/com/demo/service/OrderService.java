package com.demo.service;

import com.demo.dao.OrderDao;
import com.demo.dao.OrderItemDao;
import com.demo.entity.*;
import com.demo.repository.OrderItemRepository;
import com.demo.repository.OrderRepository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;

    public OrderService(
            @Qualifier("myBatisOrderDao")
            OrderDao orderDao,

            @Qualifier("myBatisOrderItemDao")
            OrderItemDao orderItemDao) {

        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
    }
    
    public Order findUserOrder(Long orderId, Long userId) {
        return orderDao.findByIdAndUserId(orderId, userId)
                .orElse(null);
    }
    
    @Transactional
    // 功能：建立新資料。
    public Long createOrder(Order order, List<CartItem> cartItems) {
        order.setOrderTime(LocalDateTime.now());
        Order savedOrder = orderDao.save(order);

        for (CartItem cartItem : cartItems) {
            OrderItem item = new OrderItem();
            item.setOrderId(savedOrder.getId());
            item.setProductId(cartItem.getProduct().getId());
            item.setProductName(cartItem.getProduct().getName());
            item.setProductPrice(cartItem.getProduct().getPrice());
            item.setQuantity(cartItem.getQuantity());
            orderItemDao.save(item);
        }
        return savedOrder.getId();
    }
    @Transactional
    // 功能：計算總金額，新增訂單主檔及訂單明細。
    // Controller 的 checkout() 會呼叫這個方法。
    public Long createOrder(Long userId, List<CartItem> cart) {
    	BigDecimal total = cart.stream()
             .map(CartItem::getSubtotal)
             .reduce(BigDecimal.ZERO, BigDecimal::add);

     Order order = new Order();
     order.setUserId(userId);
     order.setTotalPrice(total);
     order.setStatus("已成立");

    
     // 原本新增訂單與明細的程式放在這裡
     return createOrder(order, cart);
 }
    // 功能：查詢並回傳需要的資料。
    public List<Order> findByUserId(Long userId) {
        return orderDao.findByUserIdOrderByOrderTimeAsc(userId);
    }

    // 功能：查詢並回傳需要的資料。
    public List<OrderItem> findItemsByOrderId(Long orderId) {
        return orderItemDao.findByOrderId(orderId);
    }

    /** 管理者查詢全部訂單，依時間升冪。 */
    // 功能：查詢並回傳需要的資料。
    public List<Order> findAll() {
        return orderDao.findAllByOrderByOrderTimeAsc();
    }

    /** 管理者依編號查詢任一筆訂單。 */
    // 功能：查詢並回傳需要的資料。
    public Optional<Order> findById(Long orderId) {
        return orderDao.findById(orderId);
    }

    /**
     * ApiAdminController.orders() 會呼叫此方法。
     * 此方法再帶到 OrderDaoMyBatisImpl.findAdminPage()，最後執行 XML 的 LIMIT/OFFSET。
     */
    @Transactional(readOnly = true)
    public List<Order> findAdminPage(String keyword, int offset, int size) {
        return orderDao.findAdminPage(keyword, offset, size);
    }

    /** Controller 用此總筆數計算管理者訂單的 totalPages。 */
    @Transactional(readOnly = true)
    public long countAdminPage(String keyword) 
    { return orderDao.countAdminPage(keyword); }
    
    
}
