package com.plantstore.controller;

import com.plantstore.dao.UserDao;
import com.plantstore.model.Customer;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AccountController {
    private final UserDao userDao;

    public AccountController(UserDao userDao) {
        this.userDao = userDao;
    }

    @GetMapping("/login")
    public String showAccountPage() {
        return "account";
    }

    @PostMapping("/register")
    public String register(@RequestParam String firstName, @RequestParam String lastName,
                           @RequestParam String email, @RequestParam String password,
                           @RequestParam String phone, HttpSession session, Model model) {
        if (userDao.findByEmail(email) != null) {
            model.addAttribute("status", "Your email is already registered. Try logging in.");
        } else {
            Customer c = new Customer(firstName, lastName, email, password + "XXX", phone);
            userDao.store(c);
            session.setAttribute("customerId", c.getId());
        }
        model.addAttribute("status", "Account successfully created!");
        return "account";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpSession session, Model model) {
        Customer c = userDao.findByEmail(email);

        if (c != null && c.getPasswordHash().equals(password + "XXX")) {
            session.setAttribute("customerId", c.getId());
            return "checkout";
        } else {
            model.addAttribute("status", "Invalid email or password. Try again.");
        }
        return "account";
    }

}
