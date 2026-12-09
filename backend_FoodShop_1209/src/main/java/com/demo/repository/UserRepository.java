package com.demo.repository;

import com.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * JPA 提供的 User Repository。
 * 它不呼叫 DAO；方向是 UserDaoJpaImpl 呼叫這個 Repository。
 * JpaRepository 已提供 findAll、findById、count、save、delete 等基本 CRUD。
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /** 依照登入帳號查詢使用者 */
    Optional<User> findByUsername(String username);
    /** 判斷帳號是否已經存在 */
    boolean existsByUsername(String username);
}
