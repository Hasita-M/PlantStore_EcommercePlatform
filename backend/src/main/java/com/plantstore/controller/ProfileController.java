package com.plantstore.controller;

import com.plantstore.service.ProfileService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public String showProfile(
            HttpSession session,
            Model model
    ) {
        Long customerId =
                (Long) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "customer",
                profileService.getCustomer(customerId)
        );

        model.addAttribute(
                "orders",
                profileService.getPastOrders(customerId)
        );

        model.addAttribute(
                "paymentMethods",
                profileService.getPaymentMethods(customerId)
        );

        return "profile";
    }

    @PostMapping("/payment-methods")
    public String addPaymentMethod(
            @RequestParam String cardholderName,
            @RequestParam String cardType,
            @RequestParam String cardLastFour,
            @RequestParam Integer expiryMonth,
            @RequestParam Integer expiryYear,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        Long customerId =
                (Long) session.getAttribute("customerId");

        if (customerId == null) {
            return "redirect:/login";
        }

        try {
            profileService.addPaymentMethod(
                    customerId,
                    cardholderName,
                    cardType,
                    cardLastFour,
                    expiryMonth,
                    expiryYear
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Payment method saved successfully."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/profile";
    }
}