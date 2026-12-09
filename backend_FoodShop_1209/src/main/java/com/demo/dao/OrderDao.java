package com.demo.dao;

import com.demo.entity.Order;

import java.util.List;
import java.util.Optional;

/**
 * 訂單 DAO 共用規則。
 *
 * JPA 與 MyBatis 的 OrderDao 實作類別，
 * 都必須完成這些方法。
 */
public interface OrderDao {

    /** 查詢全部訂單。 */
    List<Order> findAll();

    /** 依訂單 ID 查詢一筆訂單。 */
    Optional<Order> findById(Long id);

    /** 計算訂單總筆數。 */
    long count();

    /** 查詢全部訂單，依下單時間升冪排列。 */
    List<Order> findAllByOrderByOrderTimeAsc();

    /** 查詢指定使用者訂單，依下單時間升冪排列。 */
    List<Order> findByUserIdOrderByOrderTimeAsc(Long userId);

    /** 查詢指定使用者的全部訂單。 */
    List<Order> findByUserId(Long userId);

    /** 管理者後端分頁：只向資料庫取得目前頁面的訂單。 */
    List<Order> findAdminPage(String keyword, int offset, int size);

    /** 管理者後端分頁：計算符合搜尋條件的訂單總筆數。 */
    long countAdminPage(String keyword);

    /** 新增或修改一筆訂單。 */
    Order save(Order value);

    /** 新增或修改多筆訂單。 */
    void saveAll(Iterable<Order> values);

    /** 依訂單 ID 刪除訂單。 */
    void deleteById(Long id);

    /** 依訂單物件刪除訂單。 */
    void delete(Order value);
    
    Optional<Order> findByIdAndUserId(
            Long orderId,
            Long userId
    );
}
