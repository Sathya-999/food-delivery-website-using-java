package com.tap.fooddelivery.dao.impl;

import com.tap.fooddelivery.config.DBConnection;
import com.tap.fooddelivery.dao.OrderItemDao;
import com.tap.fooddelivery.model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderItemDaoImpl implements OrderItemDao {

    private static final String INSERT_QUERY = "INSERT INTO OrderItems (orderId, menuId, quantity, itemTotal) VALUES (?, ?, ?, ?)";
    private static final String FETCH_BY_ORDER_ID_QUERY = "SELECT * FROM OrderItems WHERE orderId = ?";

    @Override
    public void addOrderItem(OrderItem orderItem) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(INSERT_QUERY)) {
            
            pstmt.setInt(1, orderItem.getOrderId());
            pstmt.setInt(2, orderItem.getMenuId());
            pstmt.setInt(3, orderItem.getQuantity());
            pstmt.setBigDecimal(4, orderItem.getItemTotal());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<OrderItem> getOrderItemsByOrder(int orderId) {
        List<OrderItem> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(FETCH_BY_ORDER_ID_QUERY)) {
            
            pstmt.setInt(1, orderId);
            try (ResultSet res = pstmt.executeQuery()) {
                while (res.next()) {
                    int id = res.getInt("orderItemId");
                    // Legacy code mapped orderItemId to 'ordItemId' in DTO/ResultSet?
                    // Legacy ordersitemimpl: FETCH_QUERY = "SELECT orderItemId...". So 'orderItemId'.
                    int menuId = res.getInt("menuId");
                    int quantity = res.getInt("quantity");
                    java.math.BigDecimal total = res.getBigDecimal("itemTotal");
                    
                    list.add(new OrderItem(id, orderId, menuId, quantity, total));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
