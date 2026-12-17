package com.plantstore.service;

import com.plantstore.dto.admin.AdminPaymentMethodResponse;
import com.plantstore.dto.admin.AdminPaymentMethodUpdateRequest;
import com.plantstore.model.PaymentMethod;
import com.plantstore.model.Role;
import com.plantstore.repository.CustomerRepository;
import com.plantstore.repository.PaymentMethodRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminPaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final CustomerRepository customerRepository;

    public AdminPaymentMethodService(
            PaymentMethodRepository paymentMethodRepository,
            CustomerRepository customerRepository
    ) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.customerRepository = customerRepository;
    }

    public List<AdminPaymentMethodResponse> getPaymentMethods(
            Long customerId
    ) {
        validateCustomer(customerId);

        return paymentMethodRepository
                .findByCustomerIdOrderByIdAsc(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AdminPaymentMethodResponse updatePaymentMethod(
            Long customerId,
            Long paymentMethodId,
            AdminPaymentMethodUpdateRequest request
    ) {
        validateCustomer(customerId);

        PaymentMethod paymentMethod = paymentMethodRepository
                .findByIdAndCustomerId(
                        paymentMethodId,
                        customerId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment method not found."
                ));

        YearMonth expiry = YearMonth.of(
                request.expiryYear(),
                request.expiryMonth()
        );

        if (expiry.isBefore(YearMonth.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Card expiry date cannot be in the past."
            );
        }

        paymentMethod.setCardholderName(
                request.cardholderName().trim()
        );

        paymentMethod.setCardType(
                request.cardType().trim()
        );

        paymentMethod.setCardLastFour(
                request.cardLastFour()
        );

        paymentMethod.setExpiryMonth(
                request.expiryMonth()
        );

        paymentMethod.setExpiryYear(
                request.expiryYear()
        );

        return toResponse(
                paymentMethodRepository.saveAndFlush(paymentMethod)
        );
    }

    private void validateCustomer(Long customerId) {
        customerRepository
                .findByIdAndRole(customerId, Role.CUSTOMER)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found."
                ));
    }

    private AdminPaymentMethodResponse toResponse(
            PaymentMethod paymentMethod
    ) {
        return new AdminPaymentMethodResponse(
                paymentMethod.getId(),
                paymentMethod.getCustomer().getId(),
                paymentMethod.getCardholderName(),
                paymentMethod.getCardType(),
                paymentMethod.getCardLastFour(),
                paymentMethod.getExpiryMonth(),
                paymentMethod.getExpiryYear(),
                paymentMethod.getIsDefault()
        );
    }
}