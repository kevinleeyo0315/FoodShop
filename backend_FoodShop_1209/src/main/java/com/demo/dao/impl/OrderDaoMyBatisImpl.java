package com.demo.dao.impl;

import com.demo.dao.OrderDao;
import com.demo.entity.Order;
import com.demo.mapper.OrderMyBatisMapper;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * OrderDao 的 MyBatis 實作。
 * 所有 CRUD 都交給 OrderMyBatisMapper 執行。
 */
@Repository("myBatisOrderDao")
@Transactional
public class OrderDaoMyBatisImpl implements OrderDao {

    private final OrderMyBatisMapper delegate;

    /**
     * 建構子注入。
     * Spring 會自動注入 OrderMyBatisMapper。
     */
    public OrderDaoMyBatisImpl(OrderMyBatisMapper delegate) {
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

    /** 接到 OrderMyBatisMapper.findAdminPage，再由同名 XML SQL 執行 LIMIT/OFFSET。 */
    @Override
    public List<Order> findAdminPage(String keyword, int offset, int size) {
        return delegate.findAdminPage(keyword, offset, size);
    }

    /** 接到 Mapper XML 的 countAdminPage，取得分頁需要的總筆數。 */
    @Override
    public long countAdminPage(String keyword) { return delegate.countAdminPage(keyword); }

    /**
     * 新增或修改訂單。
     * id 是 null：執行 INSERT。
     * id 不是 null：執行 UPDATE。
     */
    @Override
    // 功能：儲存資料。
    public Order save(Order value) {
        if (value.getId() == null) {
            delegate.insert(value);
        } else {
            delegate.update(value);
        }

        return value;
    }

    /** 逐筆新增或修改多筆訂單。 */
    @Override
    // 功能：儲存資料。
    public void saveAll(Iterable<Order> values) {
        for (Order value : values) {
            save(value);
        }
    }

    /** 依訂單 ID 刪除訂單。 */
    @Override
    // 功能：刪除指定資料。
    public void deleteById(Long id) {
        delegate.deleteById(id);
    }

    /** 依 Order 物件中的 ID 刪除訂單。 */
    @Override
    // 功能：刪除指定資料。
    public void delete(Order value) {
        if (value != null && value.getId() != null) {
            deleteById(value.getId());
        }
    }

}
