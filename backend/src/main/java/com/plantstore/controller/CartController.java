package com.plantstore.controller;

import com.plantstore.dao.ProductDao;
import com.plantstore.model.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Controller
public class CartController {
    private final ProductDao productDao;

    public CartController(ProductDao productDao) {
        this.productDao = productDao;
    }

    @GetMapping("/cart")
    public String displayCart(HttpSession session, Model model) {
        HashMap<Long, Integer> cart = (HashMap<Long, Integer>) session.getAttribute("cart");
        HashMap<Product, Integer> shoppingList = new HashMap<>();
        List<Product> list = new ArrayList<>(); //for order
        double totalPrice = 0;

        if (cart != null) {
            for (Product p : productDao.findAll()) {
                if (cart.containsKey(p.getId())) {
                    list.add(p);
                    totalPrice += p.getPrice().doubleValue() * cart.get(p.getId());
                }
            }
        }

        model.addAttribute("list", list);
        model.addAttribute("total", String.format("%.2f", totalPrice));
        return "cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam int quantity,
                            HttpSession session, Model model) {

        HashMap<Long, Integer> cart = (HashMap<Long, Integer>) session.getAttribute("cart");

        if (cart == null) {
            cart = new HashMap<>();
        }

        int qty = quantity;
        if (cart.containsKey(productId)) {
            qty = qty + cart.get(productId);
        }

        Product product = productDao.findById(productId);

        if (qty <= product.getStockQuantity()) {
            cart.put(productId, qty);
            session.setAttribute("cart", cart);
            model.addAttribute("status", "Added to cart!");
        } else {
            model.addAttribute("status", "Insufficient stock.");
        }

        model.addAttribute("product", product);
        return "product";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Long productId, @RequestParam int quantity,
                             HttpSession session, Model model) {
        HashMap<Long, Integer> cart = (HashMap<Long, Integer>) session.getAttribute("cart");

        if (quantity > 0 && quantity <= productDao.findById(productId).getStockQuantity()) {
            cart.put(productId, quantity);
        }

        return displayCart(session, model);
    }

    @PostMapping("/cart/remove")
    public String deleteItem(@RequestParam Long productId,
                                 HttpSession session, Model model) {
        HashMap<Long, Integer> cart = (HashMap<Long, Integer>) session.getAttribute("cart");
        cart.remove(productId);
        return displayCart(session, model);
    }

}
