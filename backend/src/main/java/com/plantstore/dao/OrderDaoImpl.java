package com.plantstore.dao;

import com.plantstore.model.Order;
import com.plantstore.model.OrderItem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class OrderDaoImpl implements OrderDao{
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void storeOrder(Order order) {
        entityManager.persist(order);
    }

    @Override
    public void saveItem(OrderItem item) {
        entityManager.persist(item);
    }
}
