package com.plantstore.dao;

import com.plantstore.model.Category;
import com.plantstore.model.Product;

import java.util.List;

public interface ProductDao {
    List<Product> findAll();
    List<Product> findFiltered(Long categoryId, String brand, String sort);
    List<String> findBrands();
    List<Category> findCategories();
    List<Product> search(List<Product> products, String keyword);
    Product findById(Long id);
}
