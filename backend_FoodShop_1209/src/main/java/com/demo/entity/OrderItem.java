package com.demo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_item")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Column(name = "product_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal productPrice;

    @Column(nullable = false)
    private int quantity;

    public OrderItem(){}
    // 功能：取得並回傳需要的資料。
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getOrderId(){return orderId;} public void setOrderId(Long orderId){this.orderId=orderId;}
    public Long getProductId(){return productId;} public void setProductId(Long productId){this.productId=productId;}
    // 功能：取得並回傳需要的資料。
    public String getProductName(){return productName;} public void setProductName(String productName){this.productName=productName;}
    public BigDecimal getProductPrice(){return productPrice;} public void setProductPrice(BigDecimal productPrice){this.productPrice=productPrice;}
    public int getQuantity(){return quantity;} public void setQuantity(int quantity){this.quantity=quantity;}
    // 功能：取得並回傳需要的資料。
    public BigDecimal getSubtotal(){return productPrice.multiply(BigDecimal.valueOf(quantity));}
}
