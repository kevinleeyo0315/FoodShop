package com.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.entity.User;

import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<User, Long> {
	
    Optional<User> findByUsername(String username);
    
    boolean existsByUsername(String username);
}
