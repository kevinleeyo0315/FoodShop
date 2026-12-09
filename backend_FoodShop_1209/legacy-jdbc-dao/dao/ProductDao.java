package com.demo.dao;
import com.demo.entity.Product;
import java.util.List;
public interface ProductDao extends ImplDao<Product> { List<Product> findByCategory(String category); }
