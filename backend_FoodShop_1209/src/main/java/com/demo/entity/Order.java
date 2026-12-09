package com.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Java 屬性：userId
     * MySQL 欄位：user_id
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "order_time", nullable = false)
    private LocalDateTime orderTime;

    @Column(
        name = "total_price",
        nullable = false,
        precision = 10,
        scale = 2
    )
    private BigDecimal totalPrice;

    @Column(nullable = false, length = 30)
    private String status;

    public Order() {
    }

    // 功能：取得並回傳需要的資料。
    public Long getId() {
        return id;
    }

    // 功能：設定物件欄位值。
    public void setId(Long id) {
        this.id = id;
    }

    // 功能：取得並回傳需要的資料。
    public Long getUserId() {
        return userId;
    }

    // 功能：設定物件欄位值。
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    // 功能：取得並回傳需要的資料。
    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    // 功能：設定物件欄位值。
    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }

    // 功能：取得並回傳需要的資料。
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    // 功能：設定物件欄位值。
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    // 功能：取得並回傳需要的資料。
    public String getStatus() {
        return status;
    }

    // 功能：設定物件欄位值。
    public void setStatus(String status) {
        this.status = status;
    }
}
