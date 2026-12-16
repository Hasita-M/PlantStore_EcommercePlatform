package com.plantstore.controller;

import com.plantstore.dao.ProductDao;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
                               Model model) {
        model.addAttribute("products", productDao.findFiltered(categoryId, brand, sort));
        model.addAttribute("brands", productDao.findBrands());
        model.addAttribute("categories", productDao.findCategories());
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("selectedBrand", brand);
        model.addAttribute("selectedSort", sort);
        return "product-list";
    }
}