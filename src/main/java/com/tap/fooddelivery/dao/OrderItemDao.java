package com.tap.fooddelivery.dao;

import com.tap.fooddelivery.model.OrderItem;
import java.util.List;

public interface OrderItemDao {
    void addOrderItem(OrderItem orderItem);
    List<OrderItem> getOrderItemsByOrder(int orderId);
}
