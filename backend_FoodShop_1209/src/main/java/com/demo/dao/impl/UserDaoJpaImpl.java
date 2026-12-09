package com.demo.dao.impl;

import com.demo.dao.UserDao;
import com.demo.entity.User;
import com.demo.repository.UserRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * UserDao 的 Jpa 實作。
 * 所有 CRUD 都交給 Spring Data JPA Repository 執行。
 */
@Repository("jpaUserDao")
@Transactional
public class UserDaoJpaImpl implements UserDao {

    private final UserRepository delegate;

    /** 由 Spring 注入真正執行資料庫操作的 Spring Data JPA Repository。 */
    public UserDaoJpaImpl(UserRepository delegate) {
        this.delegate = delegate;
    }

    /** 查詢資料表中的全部資料。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public List<User> findAll() {
        return delegate.findAll();
    }

    /** 依主鍵 ID 查詢一筆資料。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public Optional<User> findById(Long id) {
        return delegate.findById(id);
    }

    /** 計算資料表總筆數。 */
    @Override
    // 功能：執行「count」這個步驟並回傳處理結果。
    public long count() {
        return delegate.count();
    }

    /** 依照登入帳號查詢使用者。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public Optional<User> findByUsername(String username) {
        return delegate.findByUsername(username);
    }

    /** 判斷帳號是否已經存在。 */
    @Override
    // 功能：執行「existsByUsername」這個步驟並回傳處理結果。
    public boolean existsByUsername(String username) {
        return delegate.existsByUsername(username);
    }

    /** 新增或修改一筆資料；id 為 null 時新增，已有 id 時修改。 */
    @Override
    // 功能：儲存資料。
    public User save(User value) {
        return delegate.saveAndFlush(value);
    }

    /** 逐筆新增或修改多筆資料。 */
    @Override
    // 功能：儲存資料。
    public void saveAll(Iterable<User> values) {
        for (User value : values) {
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
    public void delete(User value) {
        deleteById(value.getId());
    }
}
