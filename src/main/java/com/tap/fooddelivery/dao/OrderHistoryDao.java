package com.tap.fooddelivery.dao;

import com.tap.fooddelivery.model.OrderHistory;
import java.util.List;

public interface OrderHistoryDao {
    void addOrderHistory(OrderHistory history);
    List<OrderHistory> getOrderHistoryByUser(int userId);
}
