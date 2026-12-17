package com.plantstore;

import com.plantstore.model.Customer;
import com.plantstore.model.PaymentMethod;
import com.plantstore.model.Role;
import com.plantstore.repository.CustomerRepository;
import com.plantstore.repository.PaymentMethodRepository;
import com.plantstore.service.ProfileService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ProfileTest {

    @Autowired
    private ProfileService profileService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Customer customer;
    private Customer otherCustomer;

    private int expiryYear;

    @BeforeEach
    void setUp() {

        customer = createCustomer("Profile", "Customer");

        otherCustomer = createCustomer("Other", "Customer");

        expiryYear = YearMonth.now().getYear() + 2;
    }

    private Customer createCustomer(
            String firstName,
            String lastName
    ) {
        Customer customer = new Customer();

        customer.setFirstName(firstName);
        customer.setLastName(lastName);

        customer.setEmail(
                UUID.randomUUID() + "@example.com"
        );

        customer.setPasswordHash(
                passwordEncoder.encode("TestPassword123")
        );

        customer.setPhone("403-555-0100");
        customer.setRole(Role.CUSTOMER);

        return customerRepository.saveAndFlush(customer);
    }

    private void addTestCard(Long customerId) {

        profileService.addPaymentMethod(
                customerId,
                "Test Customer",
                "VISA",
                "4242",
                12,
                expiryYear
        );
    }

    // Test 1: View account details

    @Test
    void customerCanViewAccountDetails() {

        Customer result =
                profileService.getCustomer(customer.getId());

        assertEquals(customer.getId(), result.getId());

        assertEquals("Profile", result.getFirstName());

        assertEquals("Customer", result.getLastName());

        assertEquals(customer.getEmail(), result.getEmail());
    }

    // Test 2: Customer does not exist

    @Test
    void nonexistentCustomerReturnsNotFound() {

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> profileService.getCustomer(
                                Long.MAX_VALUE
                        )
                );

        assertEquals(
                404,
                exception.getStatusCode().value()
        );
    }

    // Test 3: Admin cannot be treated as a customer

    @Test
    void adminCannotAccessCustomerProfile() {

        customer.setRole(Role.ADMIN);

        customerRepository.saveAndFlush(customer);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> profileService.getCustomer(
                                customer.getId()
                        )
                );

        assertEquals(
                404,
                exception.getStatusCode().value()
        );
    }

    // Test 4: New customer has no past orders

    @Test
    void newCustomerHasNoPastOrders() {

        assertTrue(
                profileService
                        .getPastOrders(customer.getId())
                        .isEmpty()
        );
    }

    // Test 5: New customer has no saved cards

    @Test
    void newCustomerHasNoPaymentMethods() {

        assertTrue(
                profileService
                        .getPaymentMethods(customer.getId())
                        .isEmpty()
        );
    }

    // Test 6: Customer can save a mock payment card

    @Test
    void customerCanSavePaymentMethod() {

        addTestCard(customer.getId());

        List<PaymentMethod> cards =
                paymentMethodRepository
                        .findByCustomerIdOrderByIdAsc(
                                customer.getId()
                        );

        assertEquals(1, cards.size());

        PaymentMethod card = cards.get(0);

        assertEquals("VISA", card.getCardType());

        assertEquals("4242", card.getCardLastFour());

        assertEquals(12, card.getExpiryMonth());

        assertEquals(expiryYear, card.getExpiryYear());

        assertNotNull(card.getMockPaymentToken());
    }

    // Test 7: First saved card becomes default

    @Test
    void firstPaymentMethodIsDefault() {

        addTestCard(customer.getId());

        List<PaymentMethod> cards =
                profileService.getPaymentMethods(
                        customer.getId()
                );

        assertEquals(1, cards.size());

        assertTrue(cards.get(0).getIsDefault());
    }

    // Test 8: Second card does not become default

    @Test
    void secondPaymentMethodIsNotDefault() {

        addTestCard(customer.getId());

        profileService.addPaymentMethod(
                customer.getId(),
                "Test Customer",
                "MASTERCARD",
                "1234",
                10,
                expiryYear
        );

        List<PaymentMethod> cards =
                profileService.getPaymentMethods(
                        customer.getId()
                );

        assertEquals(2, cards.size());

        assertTrue(cards.get(0).getIsDefault());

        assertFalse(cards.get(1).getIsDefault());
    }

    // Test 9: Invalid or expired cards are rejected

    @Test
    void invalidPaymentMethodIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> profileService.addPaymentMethod(
                        customer.getId(),
                        "Test Customer",
                        "VISA",
                        "123",
                        12,
                        expiryYear
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> profileService.addPaymentMethod(
                        customer.getId(),
                        "Test Customer",
                        "VISA",
                        "4242",
                        13,
                        expiryYear
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> profileService.addPaymentMethod(
                        customer.getId(),
                        "Test Customer",
                        "VISA",
                        "4242",
                        1,
                        YearMonth.now().getYear() - 1
                )
        );

        assertTrue(
                profileService
                        .getPaymentMethods(customer.getId())
                        .isEmpty()
        );
    }

    // Test 10: Saved cards are isolated by customer

    @Test
    void paymentMethodsAreIsolatedByCustomer() {

        addTestCard(customer.getId());

        List<PaymentMethod> customerCards =
                profileService.getPaymentMethods(
                        customer.getId()
                );

        List<PaymentMethod> otherCustomerCards =
                profileService.getPaymentMethods(
                        otherCustomer.getId()
                );

        assertEquals(1, customerCards.size());

        assertTrue(otherCustomerCards.isEmpty());

        assertEquals(
                customer.getId(),
                customerCards.get(0).getCustomer().getId()
        );
    }
}