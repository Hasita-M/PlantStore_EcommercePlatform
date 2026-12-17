package com.plantstore.dao;

import com.plantstore.model.Order;
import com.plantstore.model.OrderItem;

public interface OrderDao {
    void storeOrder(Order order);
    void saveItem(OrderItem item);
}
