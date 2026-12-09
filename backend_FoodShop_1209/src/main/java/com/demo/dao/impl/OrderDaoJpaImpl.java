package com.demo.dao.impl;

import com.demo.dao.OrderDao;
import com.demo.entity.Order;
import com.demo.repository.OrderRepository;

import java.util.List;
import java.util.Optional;
import java.util.Locale;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * OrderDao 的 JPA 實作。
 * 所有資料庫操作都交給 OrderRepository 執行。
 */
@Repository("jpaOrderDao")
@Transactional
public class OrderDaoJpaImpl implements OrderDao {

    private final OrderRepository delegate;

    /**
     * 建構子注入 OrderRepository。
     */
    public OrderDaoJpaImpl(OrderRepository delegate) {
        this.delegate = delegate;
    }

    /** 查詢全部訂單。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public List<Order> findAll() {
        return delegate.findAll();
    }

    /** 依訂單 ID 查詢一筆訂單。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public Optional<Order> findById(Long id) {
        return delegate.findById(id);
    }

    /** 計算訂單總筆數。 */
    @Override
    // 功能：執行「count」這個步驟並回傳處理結果。
    public long count() {
        return delegate.count();
    }

    /** 查詢全部訂單，依下單時間由舊到新排列。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public List<Order> findAllByOrderByOrderTimeAsc() {
        return delegate.findAllByOrderByOrderTimeAsc();
    }

    /** 查詢指定使用者的訂單，依下單時間由舊到新排列。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public List<Order> findByUserIdOrderByOrderTimeAsc(Long userId) {
        return delegate.findByUserIdOrderByOrderTimeAsc(userId);
    }

    /** 查詢指定使用者的全部訂單。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public List<Order> findByUserId(Long userId) {
        return delegate.findByUserId(userId);
    }
    
    @Override
    // 功能：使用訂單 ID 與使用者 ID 查詢訂單。
    public Optional<Order> findByIdAndUserId(
         Long orderId,
         Long userId) {

     return delegate.findByIdAndUserId(
             orderId,
             userId
     );
    }

    /** JPA 備用實作；目前 Service 使用 myBatisOrderDao，正式分頁 SQL 位於 Mapper XML。 */
    @Override
    public List<Order> findAdminPage(String keyword, int offset, int size) {
        List<Order> matched = filter(keyword);
        int from = Math.min(offset, matched.size());
        int to = Math.min(from + size, matched.size());
        return matched.subList(from, to);
    }

    @Override
    public long countAdminPage(String keyword) { return filter(keyword).size(); }

    private List<Order> filter(String keyword) {
        String value = keyword == null ? "" : keyword.toLowerCase(Locale.ROOT);
        return delegate.findAll().stream()
                .filter(order -> value.isBlank()
                        || String.valueOf(order.getId()).contains(value)
                        || String.valueOf(order.getStatus()).toLowerCase(Locale.ROOT).contains(value))
                .sorted((a, b) -> b.getId().compareTo(a.getId())).toList();
    }

    /** 新增或修改訂單。 */
    @Override
    // 功能：儲存資料。
    public Order save(Order value) {
        return delegate.saveAndFlush(value);
    }

    /** 新增或修改多筆訂單。 */
    @Override
    // 功能：儲存資料。
    public void saveAll(Iterable<Order> values) {
        delegate.saveAll(values);
        delegate.flush();
    }

    /** 依訂單 ID 刪除訂單。 */
    @Override
    // 功能：刪除指定資料。
    public void deleteById(Long id) {
        delegate.deleteById(id);
    }

    /** 依訂單物件刪除訂單。 */
    @Override
    // 功能：刪除指定資料。
    public void delete(Order value) {
        if (value != null && value.getId() != null) {
            delegate.delete(value);
        }
    }
}
