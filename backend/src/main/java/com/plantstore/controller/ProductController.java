package com.plantstore.controller;

import com.plantstore.dao.ProductDao;
import com.plantstore.model.Product;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ProductController {

    private final ProductDao productDao;

    public ProductController(ProductDao productDao) {
        this.productDao = productDao;
    }

    @GetMapping({"/", "/products"})
    public String showProducts(@RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false) String brand,
                               @RequestParam(required = false) String sort,
                               @RequestParam(required = false) String searchWords,
                               Model model) {
        List<Product> products = productDao.findFiltered(categoryId, brand, sort);
        if (searchWords != null && !searchWords.isBlank()) {
            products = productDao.search(products, searchWords);
        }
        model.addAttribute("products", products);
        model.addAttribute("brands", productDao.findBrands());
        model.addAttribute("categories", productDao.findCategories());
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("selectedBrand", brand);
        model.addAttribute("selectedSort", sort);
        return "product-list";
    }

    @GetMapping("/products/{id}")
    public String showProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", productDao.findById(id));
        return "product";
    }
}