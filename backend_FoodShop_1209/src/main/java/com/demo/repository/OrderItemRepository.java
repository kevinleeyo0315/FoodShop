package com.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.entity.OrderItem;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
	
    List<OrderItem> findByOrderIdOrderByIdAsc(Long orderId);

	List<OrderItem> findByOrderId(Long orderId);

}
