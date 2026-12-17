package com.plantstore.service;

import com.plantstore.dto.admin.AdminAddressResponse;
import com.plantstore.dto.admin.AdminAddressUpdateRequest;
import com.plantstore.model.Address;
import com.plantstore.model.AddressType;
import com.plantstore.model.Role;
import com.plantstore.repository.AddressRepository;
import com.plantstore.repository.CustomerRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminAddressService {

    private final AddressRepository addressRepository;
    private final CustomerRepository customerRepository;

    public AdminAddressService(
            AddressRepository addressRepository,
            CustomerRepository customerRepository
    ) {
        this.addressRepository = addressRepository;
        this.customerRepository = customerRepository;
    }

    public List<AdminAddressResponse> getShippingAddresses(
            Long customerId
    ) {
        validateCustomer(customerId);

        return addressRepository
                .findByCustomerIdAndAddressTypeOrderByIdAsc(
                        customerId,
                        AddressType.SHIPPING
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AdminAddressResponse updateShippingAddress(
            Long customerId,
            Long addressId,
            AdminAddressUpdateRequest request
    ) {
        validateCustomer(customerId);

        Address address = addressRepository
                .findByIdAndCustomerIdAndAddressType(
                        addressId,
                        customerId,
                        AddressType.SHIPPING
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Shipping address not found."
                ));

        address.setRecipientName(
                request.recipientName().trim()
        );

        address.setStreet(
                request.street().trim()
        );

        address.setApartment(
                trimToNull(request.apartment())
        );

        address.setCity(
                request.city().trim()
        );

        address.setProvince(
                request.province().trim()
        );

        address.setPostalCode(
                request.postalCode().trim()
        );

        address.setCountry(
                request.country().trim()
        );

        address.setPhone(
                trimToNull(request.phone())
        );

        Address updatedAddress =
                addressRepository.saveAndFlush(address);

        return toResponse(updatedAddress);
    }

    private void validateCustomer(Long customerId) {
        customerRepository
                .findByIdAndRole(customerId, Role.CUSTOMER)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found."
                ));
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private AdminAddressResponse toResponse(Address address) {
        return new AdminAddressResponse(
                address.getId(),
                address.getCustomer().getId(),
                address.getRecipientName(),
                address.getStreet(),
                address.getApartment(),
                address.getCity(),
                address.getProvince(),
                address.getPostalCode(),
                address.getCountry(),
                address.getPhone(),
                address.getAddressType().name(),
                address.getIsDefault()
        );
    }
}