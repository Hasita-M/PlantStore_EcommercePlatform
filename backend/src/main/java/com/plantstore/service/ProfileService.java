package com.plantstore.service;

import com.plantstore.model.Customer;
import com.plantstore.model.Order;
import com.plantstore.model.PaymentMethod;
import com.plantstore.model.Role;
import com.plantstore.repository.CustomerRepository;
import com.plantstore.repository.OrderRepository;
import com.plantstore.repository.PaymentMethodRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProfileService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final PaymentMethodRepository paymentMethodRepository;

    public ProfileService(
            CustomerRepository customerRepository,
            OrderRepository orderRepository,
            PaymentMethodRepository paymentMethodRepository
    ) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.paymentMethodRepository = paymentMethodRepository;
    }

    public Customer getCustomer(Long customerId) {
        return customerRepository
                .findByIdAndRole(customerId, Role.CUSTOMER)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found."
                ));
    }

    public List<Order> getPastOrders(Long customerId) {
        getCustomer(customerId);

        return orderRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public List<PaymentMethod> getPaymentMethods(Long customerId) {
        getCustomer(customerId);

        return paymentMethodRepository
                .findByCustomerIdOrderByIdAsc(customerId);
    }

    @Transactional
    public void addPaymentMethod(
            Long customerId,
            String cardholderName,
            String cardType,
            String cardLastFour,
            Integer expiryMonth,
            Integer expiryYear
    ) {
        Customer customer = getCustomer(customerId);

        if (cardholderName == null ||
                cardholderName.isBlank() ||
                cardholderName.length() > 200) {
            throw new IllegalArgumentException(
                    "Invalid cardholder name."
            );
        }

        if (!List.of("VISA", "MASTERCARD", "AMEX")
                .contains(cardType)) {
            throw new IllegalArgumentException(
                    "Invalid card type."
            );
        }

        if (cardLastFour == null ||
                !cardLastFour.matches("[0-9]{4}")) {
            throw new IllegalArgumentException(
                    "Enter exactly four digits."
            );
        }

        if (expiryMonth == null ||
                expiryMonth < 1 ||
                expiryMonth > 12 ||
                expiryYear == null ||
                expiryYear < 2000 ||
                expiryYear > 2100) {
            throw new IllegalArgumentException(
                    "Invalid expiry date."
            );
        }

        if (YearMonth.of(expiryYear, expiryMonth)
                .isBefore(YearMonth.now())) {
            throw new IllegalArgumentException(
                    "Card has expired."
            );
        }

        boolean firstCard = paymentMethodRepository
                .findByCustomerIdOrderByIdAsc(customerId)
                .isEmpty();

        PaymentMethod paymentMethod = new PaymentMethod();

        paymentMethod.setCustomer(customer);
        paymentMethod.setCardholderName(cardholderName.trim());
        paymentMethod.setCardType(cardType);
        paymentMethod.setCardLastFour(cardLastFour);
        paymentMethod.setExpiryMonth(expiryMonth);
        paymentMethod.setExpiryYear(expiryYear);
        paymentMethod.setMockPaymentToken(
                "mock-" + UUID.randomUUID()
        );
        paymentMethod.setIsDefault(firstCard);

        paymentMethodRepository.save(paymentMethod);
    }
}