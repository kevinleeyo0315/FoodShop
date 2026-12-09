package com.demo.dao;

import com.demo.entity.Product;
import java.util.*;


public interface ProductDao {
    List<Product> findAll();
    Optional<Product> findById(Long id);
    long count();
    List<Product> findByCategoryOrderByIdAsc(String category);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
    Product save(Product value);
    void saveAll(Iterable<Product> values);
    void deleteById(Long id);
    void delete(Product value);
}
