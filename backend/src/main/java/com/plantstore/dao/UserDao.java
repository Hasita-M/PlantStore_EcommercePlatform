package com.plantstore.dao;

import com.plantstore.model.Customer;

public interface UserDao {
    Customer findByEmail(String email);
    void store(Customer customer);
    public Customer findById(Long id);
}
