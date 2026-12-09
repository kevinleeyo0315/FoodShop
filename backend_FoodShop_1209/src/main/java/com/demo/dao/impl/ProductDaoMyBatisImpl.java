package com.demo.dao.impl;

import com.demo.dao.ProductDao;
import com.demo.entity.Product;
import com.demo.mapper.ProductMyBatisMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * ProductDao 的 MyBatis 實作。
 * 所有 CRUD 都交給 MyBatis Mapper 執行。
 */
@Repository("myBatisProductDao")
@Transactional
public class ProductDaoMyBatisImpl implements ProductDao {

    private final ProductMyBatisMapper delegate;

    /** 由 Spring 注入真正執行資料庫操作的 MyBatis Mapper。 */
    public ProductDaoMyBatisImpl(ProductMyBatisMapper delegate) {
        this.delegate = delegate;
    }

    /** 查詢資料表中的全部資料。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public List<Product> findAll() {
        return delegate.findAll();
    }

    /** 依主鍵 ID 查詢一筆資料。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public Optional<Product> findById(Long id) {
        return delegate.findById(id);
    }

    /** 計算資料表總筆數。 */
    @Override
    // 功能：執行「count」這個步驟並回傳處理結果。
    public long count() {
        return delegate.count();
    }

    /** 依照商品類別查詢，並按 ID 升冪排列。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public List<Product> findByCategoryOrderByIdAsc(String category) {
        return delegate.findByCategoryOrderByIdAsc(category);
    }

    @Override
    public boolean existsByName(String name) { return delegate.existsByName(name); }

    @Override
    public boolean existsByNameAndIdNot(String name, Long id) {
        return delegate.existsByNameAndIdNot(name, id);
    }

    /** 新增或修改一筆資料；id 為 null 時新增，已有 id 時修改。 */
    @Override
    // 功能：儲存資料。
    public Product save(Product value) {
        if (value.getId() == null) {
                    delegate.insert(value);
                } else {
                    delegate.update(value);
                }
                return value;
    }

    /** 逐筆新增或修改多筆資料。 */
    @Override
    // 功能：儲存資料。
    public void saveAll(Iterable<Product> values) {
        for (Product value : values) {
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
    public void delete(Product value) {
        deleteById(value.getId());
    }
}
