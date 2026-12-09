package com.demo.dao;

import com.demo.entity.User;
import java.util.*;


public interface UserDao {
    List<User> findAll();
    Optional<User> findById(Long id);
    long count();
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    User save(User value);
    void saveAll(Iterable<User> values);
    void deleteById(Long id);
    void delete(User value);
}
