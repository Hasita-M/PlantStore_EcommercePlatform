package com.plantstore.service.admin;

import com.plantstore.dto.admin.AdminCustomerResponse;
import com.plantstore.dto.admin.AdminCustomerUpdateRequest;
import com.plantstore.entity.Customer;
import com.plantstore.entity.Role;
import com.plantstore.repository.CustomerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AdminCustomerService {

    private final CustomerRepository customerRepository;

    public AdminCustomerService(
            CustomerRepository customerRepository) {

        this.customerRepository = customerRepository;
    }

    // 1. Get all customers
    public List<AdminCustomerResponse> getAllCustomers() {

        return customerRepository
                .findByRoleOrderByIdAsc(Role.CUSTOMER)
                .stream()
                .map(this::toCustomerResponse)
                .toList();
    }

    // 2. Get customer by ID
    public AdminCustomerResponse getCustomerById(Long id) {

        Customer customer = findCustomer(id);

        return toCustomerResponse(customer);
    }

    // 3. Update customer information
    @Transactional
    public AdminCustomerResponse updateCustomer(
            Long id,
            AdminCustomerUpdateRequest request) {

        Customer customer = findCustomer(id);

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (customerRepository.existsByEmailIgnoreCaseAndIdNot(
                email, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setEmail(email);

        customer.setPhone(
                request.phone() == null
                        || request.phone().isBlank()
                        ? null
                        : request.phone().trim()
        );

        Customer updatedCustomer =
                customerRepository.saveAndFlush(customer);

        return toCustomerResponse(updatedCustomer);
    }

    // Helper: Find customer
    private Customer findCustomer(Long id) {

        return customerRepository
                .findByIdAndRole(id, Role.CUSTOMER)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found: " + id));
    }

    // Helper: Convert entity to DTO
    private AdminCustomerResponse toCustomerResponse(
            Customer customer) {

        return new AdminCustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getRole().name(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
}