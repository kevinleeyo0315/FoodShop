package com.demo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String category;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(length = 255)
    private String image;

    public Product() {}

    public Product(String category, String name, String description, BigDecimal price, String image) {
        this.category = category;
        this.name = name;
        this.description = description;
        this.price = price;
        this.image = image;
    }

    // 功能：取得並回傳需要的資料。
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getCategory(){return category;} public void setCategory(String category){this.category=category;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    // 功能：取得並回傳需要的資料。
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal price){this.price=price;}
    public String getImage(){return image;} public void setImage(String image){this.image=image;}
}
