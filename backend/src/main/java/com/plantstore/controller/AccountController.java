package com.plantstore.controller;

import com.plantstore.dao.UserDao;
import com.plantstore.model.Customer;
import com.plantstore.model.Role;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Locale;

@Controller
public class AccountController {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AccountController(
            UserDao userDao,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository
    ) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository =
                securityContextRepository;
    }

    @GetMapping("/login")
    public String showAccountPage() {
        return "account";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String phone,
            Model model
    ) {
        email = email.trim().toLowerCase(Locale.ROOT);

        if (firstName.isBlank() ||
                lastName.isBlank() ||
                email.isBlank() ||
                password.length() < 8 ||
                password.getBytes(
                        java.nio.charset.StandardCharsets.UTF_8
                ).length > 72 ||
                firstName.length() > 100 ||
                lastName.length() > 100 ||
                email.length() > 255 ||
                phone.length() > 30) {

            model.addAttribute(
                    "status",
                    "Invalid account details. Password must contain at least 8 characters."
            );

            return "account";
        }

        if (userDao.findByEmail(email) != null) {
            model.addAttribute(
                    "status",
                    "Your email is already registered. Try logging in."
            );

            return "account";
        }

        Customer customer = new Customer(
                firstName.trim(),
                lastName.trim(),
                email,
                passwordEncoder.encode(password),
                phone.trim()
        );

        customer.setRole(Role.CUSTOMER);

        try {
            userDao.store(customer);
        } catch (
                org.springframework.dao.DataIntegrityViolationException e
        ) {
            model.addAttribute(
                    "status",
                    "Unable to register this account."
            );

            return "account";
        }

        model.addAttribute(
                "status",
                "Account successfully created! Please log in."
        );

        return "account";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model
    ) {
        email = email.trim().toLowerCase(Locale.ROOT);

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    password
                            )
                    );

            Customer customer = userDao.findByEmail(email);

            if (customer == null ||
                    customer.getRole() != Role.CUSTOMER) {

                model.addAttribute(
                        "status",
                        "Invalid customer account."
                );

                return "account";
            }

            HttpSession session = request.getSession(true);

            request.changeSessionId();

            session.setAttribute(
                    "customerId",
                    customer.getId()
            );

            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);

            SecurityContextHolder.setContext(context);

            securityContextRepository.saveContext(
                    context,
                    request,
                    response
            );

            Object cart = session.getAttribute("cart");

            if (cart instanceof java.util.Map<?, ?> cartItems
                    && !cartItems.isEmpty()) {
                return "redirect:/checkout";
            }

            return "redirect:/profile";

        } catch (AuthenticationException e) {
            model.addAttribute(
                    "status",
                    "Invalid email or password. Try again."
            );

            return "account";
        }
    }
}