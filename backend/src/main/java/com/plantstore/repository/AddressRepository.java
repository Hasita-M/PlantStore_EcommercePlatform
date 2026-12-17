package com.plantstore.repository;

import com.plantstore.model.Address;
import com.plantstore.model.AddressType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByCustomerIdAndAddressTypeOrderByIdAsc(
            Long customerId,
            AddressType addressType
    );

    Optional<Address> findByIdAndCustomerIdAndAddressType(
            Long id,
            Long customerId,
            AddressType addressType
    );
}