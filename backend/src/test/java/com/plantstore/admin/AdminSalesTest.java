package com.plantstore.admin;

import com.plantstore.model.*;
import com.plantstore.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminSalesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    private Customer customer;
    private Customer secondCustomer;
    private Product product;
    private Order confirmedOrder;
    private Order pendingOrder;

    @BeforeEach
    void setUp() {

        customer = createCustomer("John");
        secondCustomer = createCustomer("Alice");

        product = productRepository.findById(1L)
                .orElseThrow();

        confirmedOrder = createOrder(
                customer,
                OrderStatus.CONFIRMED,
                PaymentStatus.APPROVED);

        pendingOrder = createOrder(
                customer,
                OrderStatus.PENDING,
                PaymentStatus.PENDING);

        createOrder(
                secondCustomer,
                OrderStatus.CONFIRMED,
                PaymentStatus.APPROVED);

        createOrderItem(confirmedOrder);
        createOrderItem(pendingOrder);
    }

    // Helper 1: Create temporary customer
    private Customer createCustomer(String firstName) {

        Customer customer = new Customer();

        customer.setFirstName(firstName);
        customer.setLastName("Test");
        customer.setEmail(
                UUID.randomUUID() + "@example.com");
        customer.setPasswordHash("test-only-placeholder");
        customer.setPhone("4035550100");
        customer.setRole(Role.CUSTOMER);

        return customerRepository.saveAndFlush(customer);
    }

    // Helper 2: Create temporary order
    private Order createOrder(
            Customer customer,
            OrderStatus orderStatus,
            PaymentStatus paymentStatus) {

        Order order = new Order();

        order.setOrderNumber(
                "TEST-" + UUID.randomUUID());

        order.setCustomer(customer);
        order.setSubtotal(new BigDecimal("40.00"));
        order.setTotalAmount(new BigDecimal("40.00"));

        order.setOrderStatus(orderStatus);
        order.setPaymentStatus(paymentStatus);
        order.setPaymentCardLastFour("1234");

        order.setShippingName(
                customer.getFirstName() + " Test");

        order.setShippingStreet("123 Test Street");
        order.setShippingCity("Calgary");
        order.setShippingProvince("AB");
        order.setShippingPostalCode("T2P 1J9");
        order.setShippingCountry("Canada");
        order.setShippingPhone("4035550100");

        order.setBillingAddress(
                "123 Test Street, Calgary, AB, Canada");

        return orderRepository.saveAndFlush(order);
    }

    // Helper 3: Create temporary order item
    private void createOrderItem(Order order) {

        OrderItem item = new OrderItem();

        item.setOrder(order);
        item.setProduct(product);
        item.setProductName(product.getName());
        item.setUnitPrice(new BigDecimal("20.00"));
        item.setQuantity(2);

        orderItemRepository.saveAndFlush(item);
    }

    // Test 1: View sales records
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanViewSales() throws Exception {

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath(
                        "$[?(@.id == "
                                + confirmedOrder.getId()
                                + ")]").isNotEmpty())
                .andExpect(jsonPath(
                        "$[?(@.orderStatus != 'CONFIRMED')]")
                        .isEmpty())
                .andExpect(jsonPath(
                        "$[?(@.paymentStatus != 'APPROVED')]")
                        .isEmpty());
    }

    // Test 2: Filter by customer
    @Test
    @WithMockUser(roles = "ADMIN")
    void filterByCustomer() throws Exception {

        mockMvc.perform(get("/api/admin/orders")
                        .param("customerId",
                                customer.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id")
                        .value(confirmedOrder.getId()));
    }

    // Test 3: Filter by product
    @Test
    @WithMockUser(roles = "ADMIN")
    void filterByProduct() throws Exception {

        mockMvc.perform(get("/api/admin/orders")
                        .param("productId",
                                product.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$[?(@.id == "
                                + confirmedOrder.getId()
                                + ")]").isNotEmpty())
                .andExpect(jsonPath(
                        "$[?(@.id == "
                                + pendingOrder.getId()
                                + ")]").isEmpty());
    }

    // Test 4: Filter by date
    @Test
    @WithMockUser(roles = "ADMIN")
    void filterByDate() throws Exception {

        LocalDate today = LocalDate.now();

        mockMvc.perform(get("/api/admin/orders")
                        .param("customerId",
                                customer.getId().toString())
                        .param("startDate",
                                today.minusDays(1).toString())
                        .param("endDate",
                                today.plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id")
                        .value(confirmedOrder.getId()));
    }

    // Test 5: Combined filters
    @Test
    @WithMockUser(roles = "ADMIN")
    void combinedFilters() throws Exception {

        LocalDate today = LocalDate.now();

        mockMvc.perform(get("/api/admin/orders")
                        .param("customerId",
                                customer.getId().toString())
                        .param("productId",
                                product.getId().toString())
                        .param("startDate",
                                today.minusDays(1).toString())
                        .param("endDate",
                                today.plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id")
                        .value(confirmedOrder.getId()));
    }

    // Test 6: View order details
    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanViewOrderDetails() throws Exception {

        mockMvc.perform(get("/api/admin/orders/{id}",
                        confirmedOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName")
                        .value("John Test"))
                .andExpect(jsonPath("$.items.length()")
                        .value(1))
                .andExpect(jsonPath("$.items[0].quantity")
                        .value(2))
                .andExpect(jsonPath("$.items[0].unitPrice")
                        .value(20.0))
                .andExpect(jsonPath("$.items[0].lineTotal")
                        .value(40.0))
                .andExpect(jsonPath("$.paymentCardLastFour")
                        .doesNotExist());
    }

    // Test 7: Invalid date range
    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidDateRangeIsRejected() throws Exception {

        mockMvc.perform(get("/api/admin/orders")
                        .param("startDate", "2026-12-31")
                        .param("endDate", "2026-12-01"))
                .andExpect(status().isBadRequest());
    }

    // Test 8: Invalid customer ID
    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidCustomerIdIsRejected() throws Exception {

        mockMvc.perform(get("/api/admin/orders")
                        .param("customerId", "-1"))
                .andExpect(status().isBadRequest());
    }

    // Test 9: Invalid product ID
    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidProductIdIsRejected() throws Exception {

        mockMvc.perform(get("/api/admin/orders")
                        .param("productId", "0"))
                .andExpect(status().isBadRequest());
    }

    // Test 10: Order does not exist
    @Test
    @WithMockUser(roles = "ADMIN")
    void orderNotFound() throws Exception {

        mockMvc.perform(get("/api/admin/orders/{id}",
                        Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    // Test 11: Pending order is excluded
    @Test
    @WithMockUser(roles = "ADMIN")
    void pendingOrderIsExcluded() throws Exception {

        mockMvc.perform(get("/api/admin/orders/{id}",
                        pendingOrder.getId()))
                .andExpect(status().isNotFound());
    }

    // Test 12: No matching records
    @Test
    @WithMockUser(roles = "ADMIN")
    void noMatchingRecords() throws Exception {

        mockMvc.perform(get("/api/admin/orders")
                        .param("customerId",
                                Long.toString(Long.MAX_VALUE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // Test 13: Customer cannot access sales API
    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerCannotAccessSalesAPI() throws Exception {

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isForbidden());
    }

    // Test 14: Guest cannot access sales API
    @Test
    void guestCannotAccessSalesAPI() throws Exception {

        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isUnauthorized());
    }
}