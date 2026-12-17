package com.plantstore.controller;

import com.plantstore.dao.OrderDao;
import com.plantstore.dao.ProductDao;
import com.plantstore.dao.UserDao;
import com.plantstore.model.Order;
import com.plantstore.model.OrderItem;
import com.plantstore.model.Product;
import com.plantstore.payment.CreditPayment;
import com.plantstore.payment.DebitPayment;
import com.plantstore.payment.PaymentStrategy;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import com.plantstore.model.OrderStatus;
import com.plantstore.model.PaymentStatus;

@Controller
public class CheckoutController {
    private final ProductDao productDao;
    private final UserDao userDao;
    private final OrderDao orderDao;
    private final CreditPayment credit;
    private final DebitPayment debit;

    public CheckoutController(ProductDao productDao, UserDao userDao, OrderDao orderDao,
                              CreditPayment credit, DebitPayment debit) {
        this.productDao = productDao;
        this.userDao = userDao;
        this.orderDao = orderDao;
        this.credit = credit;
        this.debit = debit;
    }

    @GetMapping("/checkout")
    public String displayCheckout(HttpSession session) {
        if (session.getAttribute("customerId") == null) {
            return "account";
        }
        return "checkout";
    }

    @Transactional
    @PostMapping("/checkout")
    public String placeOrder(@RequestParam String name, @RequestParam String street,
                             @RequestParam String city, @RequestParam String province,
                             @RequestParam String postalCode, @RequestParam String cardNumber,
                             @RequestParam String cardOpt,
                             HttpSession session, Model model) {

        Long customerId = (Long) session.getAttribute("customerId");
        HashMap<Long, Integer> cart = (HashMap<Long, Integer>) session.getAttribute("cart");

        if (customerId == null) {
            return "account";
        }

        if (cart == null || cart.isEmpty()) {
            model.addAttribute("status", "Your cart is empty.");
            return "checkout";
        }

        double totalPrice = 0;
        for (Long id : cart.keySet()) {
            Product p = productDao.findById(id);
            totalPrice = totalPrice + p.getPrice().doubleValue() * cart.get(id);
        }

        PaymentStrategy payment;

        if (cardOpt.equals("db")) {
            payment = debit;
        } else {
            payment = credit;
        }

        if (payment.pay(cardNumber) == false) {
            model.addAttribute("status", "Failed Card Authorization. Try again.");
            return "checkout";
        }

        Order order = new Order();
        order.setOrderNumber(java.util.UUID.randomUUID().toString());
        order.setCustomer(userDao.findById(customerId));
        order.setSubtotal(BigDecimal.valueOf(totalPrice));
        order.setTotalAmount(BigDecimal.valueOf(totalPrice));
        order.setShippingName(name);
        order.setShippingStreet(street);
        order.setShippingCity(city);
        order.setShippingProvince(province);
        order.setShippingPostalCode(postalCode);
        order.setShippingCountry("Canada");
        order.setBillingAddress(street + ", " + city + ", " + province + " " + postalCode);
        order.setOrderStatus(OrderStatus.CONFIRMED);
        order.setPaymentStatus(PaymentStatus.APPROVED);

        orderDao.storeOrder(order);

        ArrayList<OrderItem> items = new ArrayList<>();
        for (Long id : cart.keySet()) {
            Product p = productDao.findById(id);
            OrderItem item = new OrderItem(order, p, p.getName(), p.getPrice(), cart.get(id));
            orderDao.saveItem(item);
            items.add(item);
            p.setStockQuantity(p.getStockQuantity() - cart.get(id));
        }

        session.removeAttribute("cart");
        model.addAttribute("order", order);
        model.addAttribute("items", items);
        model.addAttribute("total", String.format("%.2f", totalPrice));
        return "summary";


    }
}
