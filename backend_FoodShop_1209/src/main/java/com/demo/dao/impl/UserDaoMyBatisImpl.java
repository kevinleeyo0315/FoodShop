package com.demo.dao.impl;

import com.demo.dao.UserDao;
import com.demo.entity.User;
import com.demo.mapper.UserMyBatisMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** UserDao 的 MyBatis 實作；所有 CRUD 都交給 MyBatis Mapper 執行。 */
@Repository("myBatisUserDao")
@Transactional
public class UserDaoMyBatisImpl implements UserDao {
    private final UserMyBatisMapper delegate;

    /** 注入真正執行資料庫操作的 MyBatis Mapper。 */
    public UserDaoMyBatisImpl(UserMyBatisMapper delegate) {
        this.delegate = delegate;
    }

    /** 查詢全部使用者。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public List<User> findAll() {
        return delegate.findAll();
    }

    /** 依使用者 ID 查詢一筆資料。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public Optional<User> findById(Long id) {
        return delegate.findById(id);
    }

    /** 計算使用者總筆數。 */
    @Override
    // 功能：執行「count」這個步驟並回傳處理結果。
    public long count() {
        return delegate.count();
    }

    /** 依登入帳號查詢使用者。 */
    @Override
    // 功能：查詢並回傳需要的資料。
    public Optional<User> findByUsername(String username) {
        return delegate.findByUsername(username);
    }

    /** 判斷登入帳號是否已存在。 */
    @Override
    // 功能：執行「existsByUsername」這個步驟並回傳處理結果。
    public boolean existsByUsername(String username) {
        return delegate.existsByUsername(username);
    }

    /** 新增或修改使用者；沒有 ID 時 INSERT，已有 ID 時 UPDATE。 */
    @Override
    // 功能：儲存資料。
    public User save(User value) {
        if (value.getId() == null) {
            delegate.insert(value);
        } else {
            delegate.update(value);
        }
        return value;
    }

    /** 逐筆新增或修改多筆使用者。 */
    @Override
    // 功能：儲存資料。
    public void saveAll(Iterable<User> values) {
        for (User value : values) {
            save(value);
        }
    }

    /** 依使用者 ID 刪除資料。 */
    @Override
    // 功能：刪除指定資料。
    public void deleteById(Long id) {
        delegate.deleteById(id);
    }

    /** 依物件中的 ID 刪除使用者。 */
    @Override
    // 功能：刪除指定資料。
    public void delete(User value) {
        deleteById(value.getId());
    }
}
