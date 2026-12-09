package com.demo.dao;
import java.util.List;
public interface ImplDao<T> {
    boolean add(T obj); T findById(Long id); List<T> findAll(); boolean update(T obj); boolean delete(Long id);
}
