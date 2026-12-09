package com.demo.dao.impl;

import com.demo.dao.OrderItemDao;
import com.demo.entity.OrderItem;
import com.demo.mapper.OrderItemMyBatisMapper;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * OrderItemDao 的 MyBatis 實作。
 * 所有 CRUD 都交給 OrderItemMyBatisMapper 執行。
 */
@Repository("myBatisOrderItemDao")
@Transactional
public class OrderItemDaoMyBatisImpl implements OrderItemDao {

    private final OrderItemMyBatisMapper delegate;

    /**
     * 建構子注入。
     * Spring 會自動注入 OrderItemMyBatisMapper。
     */
    public OrderItemDaoMyBatisImpl(
            OrderItemMyBatisMapper delegate) {
        this.delegate = delegate;
    }

    /** 查詢全部訂單明細。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public List<OrderItem> findAll() {
        return delegate.findAll();
    }

    /** 依訂單明細 ID 查詢一筆資料。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public Optional<OrderItem> findById(Long id) {
        return delegate.findById(id);
    }

    /** 計算訂單明細總筆數。 */
    @Override
    // 功能：執行「count」這個步驟並回傳處理結果。
    public long count() {
        return delegate.count();
    }

    /** 依訂單編號查詢該訂單的所有商品明細。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public List<OrderItem> findByOrderId(Long orderId) {
        return delegate.findByOrderId(orderId);
    }

    /**
     * 新增或修改訂單明細。
     * id 是 null：執行 INSERT。
     * id 不是 null：執行 UPDATE。
     */
    @Override
    // 功能：儲存資料。
    public OrderItem save(OrderItem value) {
        if (value.getId() == null) {
            delegate.insert(value);
        } else {
            delegate.update(value);
        }

        return value;
    }

    /** 逐筆新增或修改多筆訂單明細。 */
    @Override
    // 功能：儲存資料。
    public void saveAll(Iterable<OrderItem> values) {
        for (OrderItem value : values) {
            save(value);
        }
    }

    /** 依訂單明細 ID 刪除資料。 */
    @Override
    // 功能：刪除指定資料。
    public void deleteById(Long id) {
        delegate.deleteById(id);
    }

    /** 依 OrderItem 物件中的 ID 刪除資料。 */
    @Override
    // 功能：刪除指定資料。
    public void delete(OrderItem value) {
        if (value != null && value.getId() != null) {
            deleteById(value.getId());
        }
    }
}
