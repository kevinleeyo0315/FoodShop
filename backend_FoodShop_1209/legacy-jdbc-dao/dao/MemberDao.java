package com.restaurant.app.dao;
import com.restaurant.app.entity.Member;
public interface MemberDao extends ImplDao<Member> {
    Member findByUsername(String username); boolean existsByUsername(String username);
}
