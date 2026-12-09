package com.demo.entity;
import java.math.BigDecimal;
public class CartItem {
    private Product product; private int quantity;
    public CartItem(){}
    public CartItem(Product product,int quantity){this.product=product;this.quantity=quantity;}
    // 功能：取得並回傳需要的資料。
    public Product getProduct(){return product;} public void setProduct(Product product){this.product=product;}
    public int getQuantity(){return quantity;} public void setQuantity(int quantity){this.quantity=quantity;}
    public BigDecimal getSubtotal(){return product.getPrice().multiply(BigDecimal.valueOf(quantity));}
}
