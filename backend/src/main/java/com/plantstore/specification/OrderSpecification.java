package com.plantstore.specification;

import com.plantstore.model.Order;
import com.plantstore.model.OrderItem;
import com.plantstore.model.OrderStatus;
import com.plantstore.model.PaymentStatus;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderSpecification {

    public static Specification<Order> filterOrders(
            Long customerId,
            Long productId,
            LocalDate startDate,
            LocalDate endDate) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // 1. Only confirmed orders
            predicates.add(criteriaBuilder.equal(
                    root.get("orderStatus"),
                    OrderStatus.CONFIRMED));

            // 2. Only approved payments
            predicates.add(criteriaBuilder.equal(
                    root.get("paymentStatus"),
                    PaymentStatus.APPROVED));

            // 3. Filter by customer
            if (customerId != null) {

                predicates.add(criteriaBuilder.equal(
                        root.get("customer").get("id"),
                        customerId));
            }

            // 4. Filter by product
            if (productId != null) {

                Subquery<Long> subquery =
                        query.subquery(Long.class);

                Root<OrderItem> orderItem =
                        subquery.from(OrderItem.class);

                subquery.select(orderItem.get("id"));

                subquery.where(
                        criteriaBuilder.equal(
                                orderItem.get("order").get("id"),
                                root.get("id")),

                        criteriaBuilder.equal(
                                orderItem.get("product").get("id"),
                                productId)
                );

                predicates.add(
                        criteriaBuilder.exists(subquery));
            }

            // 5. Filter by start date
            if (startDate != null) {

                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("createdAt"),
                                startDate.atStartOfDay()));
            }

            // 6. Filter by end date
            if (endDate != null) {

                predicates.add(
                        criteriaBuilder.lessThan(
                                root.get("createdAt"),
                                endDate.plusDays(1)
                                        .atStartOfDay()));
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0]));
        };
    }
}