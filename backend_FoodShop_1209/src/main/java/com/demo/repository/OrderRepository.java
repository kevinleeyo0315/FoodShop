package com.demo.repository;

import com.demo.entity.Order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository
        extends JpaRepository<Order, Long> {

    List<Order> findAllByOrderByOrderTimeAsc();

    List<Order> findByUserIdOrderByOrderTimeAsc( Long userId);

    List<Order> findByUserId(Long userId);
    
	Optional<Order> findByIdAndUserId(Long orderId, Long userId);
}