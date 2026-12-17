package com.plantstore.service.admin;

import com.plantstore.dto.admin.AdminOrderResponse;
import com.plantstore.dto.admin.AdminOrderDetailResponse;
import com.plantstore.dto.admin.AdminOrderItemResponse;

import com.plantstore.model.Order;
import com.plantstore.model.OrderItem;
import com.plantstore.model.OrderStatus;
import com.plantstore.model.PaymentStatus;

import com.plantstore.repository.OrderRepository;
import com.plantstore.repository.OrderItemRepository;
import com.plantstore.specification.OrderSpecification;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminSalesService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public AdminSalesService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    // 1. Get sales records with optional filters
    public List<AdminOrderResponse> getAllOrders(
            Long customerId,
            Long productId,
            LocalDate startDate,
            LocalDate endDate) {

        validateFilters(
                customerId, productId, startDate, endDate);

        return orderRepository.findAll(
                        OrderSpecification.filterOrders(
                                customerId,
                                productId,
                                startDate,
                                endDate),
                        Sort.by(
                                Sort.Direction.DESC,
                                "createdAt", "id"))
                .stream()
                .map(this::toOrderResponse)
                .toList();
    }

    // 2. Get order details
    public AdminOrderDetailResponse getOrderDetails(Long id) {

        Order order = orderRepository.findById(id)
                .filter(o ->
                        o.getOrderStatus() == OrderStatus.CONFIRMED
                                && o.getPaymentStatus() == PaymentStatus.APPROVED)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sales order not found: " + id));

        List<AdminOrderItemResponse> items =
                orderItemRepository
                        .findByOrderIdOrderByIdAsc(id)
                        .stream()
                        .map(this::toOrderItemResponse)
                        .toList();

        return new AdminOrderDetailResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomer().getId(),
                getCustomerName(order),
                order.getCustomer().getEmail(),

                order.getSubtotal(),
                order.getTotalAmount(),

                order.getOrderStatus().name(),
                order.getPaymentStatus().name(),

                order.getShippingName(),
                order.getShippingStreet(),
                order.getShippingApartment(),
                order.getShippingCity(),
                order.getShippingProvince(),
                order.getShippingPostalCode(),
                order.getShippingCountry(),
                order.getShippingPhone(),

                order.getBillingAddress(),

                order.getCreatedAt(),

                items
        );
    }

    // 3. Validate filter parameters
    private void validateFilters(
            Long customerId,
            Long productId,
            LocalDate startDate,
            LocalDate endDate) {

        if (customerId != null && customerId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer ID must be positive");
        }

        if (productId != null && productId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product ID must be positive");
        }

        if (startDate != null
                && endDate != null
                && startDate.isAfter(endDate)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date cannot be after end date");
        }

        if (endDate != null
                && endDate.equals(LocalDate.MAX)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date is out of range");
        }
    }

    // 4. Convert Order entity to response DTO
    private AdminOrderResponse toOrderResponse(Order order) {

        return new AdminOrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomer().getId(),
                getCustomerName(order),
                order.getCustomer().getEmail(),
                order.getSubtotal(),
                order.getTotalAmount(),
                order.getOrderStatus().name(),
                order.getPaymentStatus().name(),
                order.getCreatedAt()
        );
    }

    // 5. Convert OrderItem entity to response DTO
    private AdminOrderItemResponse toOrderItemResponse(
            OrderItem item) {

        BigDecimal lineTotal = item.getUnitPrice()
                .multiply(
                        BigDecimal.valueOf(item.getQuantity()));

        return new AdminOrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProductName(),
                item.getUnitPrice(),
                item.getQuantity(),
                lineTotal
        );
    }

    // 6. Get customer full name
    private String getCustomerName(Order order) {

        return order.getCustomer().getFirstName()
                + " "
                + order.getCustomer().getLastName();
    }
}