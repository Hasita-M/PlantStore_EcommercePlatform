package com.plantstore.dao;

import com.plantstore.model.Category;
import com.plantstore.model.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class ProductDaoImpl implements ProductDao {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Product> findAll() {
        return entityManager.createQuery("SELECT p FROM Product p", Product.class)
                .getResultList();
    }
    @Override
    public List<Product> findFiltered(Long categoryId, String brand, String sort) {
        String sortOrder = "p.name ASC";
        if ("nameDesc".equals(sort)) sortOrder = "p.name DESC";
        if ("priceAsc".equals(sort)) sortOrder = "p.price ASC";
        if ("priceDesc".equals(sort)) sortOrder = "p.price DESC";

        return entityManager.createQuery("SELECT p FROM Product p "
                        + "WHERE (:categoryId IS NULL OR p.category.id = :categoryId) "
                        + "AND (:brand IS NULL OR :brand = '' OR p.brand = :brand) "
                        + "ORDER BY " + sortOrder,
                        Product.class)
                .setParameter("categoryId", categoryId)
                .setParameter("brand", brand).getResultList();
    }

    @Override
    public List<String> findBrands() {
        return entityManager.createQuery("SELECT DISTINCT p.brand FROM Product p ORDER BY p.brand", String.class)
                .getResultList();
    }

    @Override
    public List<Category> findCategories() {
        return entityManager.createQuery("SELECT c FROM Category c ORDER BY c.name", Category.class)
                .getResultList();
    }

    @Override
    public List<Product> search(List<Product> products,  String keyword) {
        String word = keyword.toLowerCase();
        List<Product> results = new ArrayList<>();

        for (Product p : products) {
            String name = p.getName().toLowerCase();
            String description = p.getDescription();
            if (description == null){
                description = "";
            }

            if (name.contains(word) || description.toLowerCase().contains(word)) {
                results.add(p);
            }
        }
        return results;
    }

    @Override
    public Product findById(Long id) {
        return entityManager.find(Product.class, id);
    }
}
