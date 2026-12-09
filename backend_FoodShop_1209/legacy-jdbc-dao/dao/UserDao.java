package com.demo.dao;
import com.demo.entity.User;
public interface UserDao extends ImplDao<User> {
    User findByUsername(String username); boolean existsByUsername(String username);
}
