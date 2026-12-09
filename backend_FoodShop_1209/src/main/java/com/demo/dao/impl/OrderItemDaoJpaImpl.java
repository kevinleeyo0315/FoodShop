package com.demo.dao.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.demo.dao.OrderItemDao;
import com.demo.entity.OrderItem;
import com.demo.repository.OrderItemRepository;

@Repository("jpaOrderItemDao")
@Transactional
public class OrderItemDaoJpaImpl implements OrderItemDao {

	    private final OrderItemRepository delegate;

	    /** 由 Spring 注入真正執行資料庫操作的 Spring Data JPA Repository。 */
	    public OrderItemDaoJpaImpl(OrderItemRepository delegate) {
	        this.delegate = delegate;
	    }

	    /** 查詢資料表中的全部資料。 */
	    @Override
	    // 功能：查詢並回傳需要的資料。
	    public List<OrderItem> findAll() {
	        return delegate.findAll();
	    }

	    /** 依主鍵 ID 查詢一筆資料。 */
	    @Override
	    // 功能：查詢並回傳需要的資料。
	    public Optional<OrderItem> findById(Long id) {
	        return delegate.findById(id);
	    }

	    /** 計算資料表總筆數。 */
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

	    /** 新增或修改一筆資料；id 為 null 時新增，已有 id 時修改。 */
	    @Override
	    // 功能：儲存資料。
	    public OrderItem save(OrderItem value) {
	        return delegate.saveAndFlush(value);
	    }

	    /** 逐筆新增或修改多筆資料。 */
	    @Override
	    // 功能：儲存資料。
	    public void saveAll(Iterable<OrderItem> values) {
	        for (OrderItem value : values) {
	                    save(value);
	                }
	    }

	    /** 依主鍵 ID 刪除資料。 */
	    @Override
	    // 功能：刪除指定資料。
	    public void deleteById(Long id) {
	        delegate.deleteById(id);
	    }

	    /** 依物件中的 ID 刪除資料。 */
	    @Override
	    // 功能：刪除指定資料。
	    public void delete(OrderItem value) {
	        deleteById(value.getId());
	    }
}
