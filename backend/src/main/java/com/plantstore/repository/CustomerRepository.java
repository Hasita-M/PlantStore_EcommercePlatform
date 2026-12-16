package com.plantstore.repository;

import com.plantstore.entity.Customer;
import com.plantstore.entity.Role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(
            String email, Long id);

    List<Customer> findByRoleOrderByIdAsc(Role role);

    Optional<Customer> findByIdAndRole(
            Long id, Role role);
}