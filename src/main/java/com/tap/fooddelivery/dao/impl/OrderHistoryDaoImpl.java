package com.tap.fooddelivery.dao.impl;

import com.tap.fooddelivery.config.DBConnection;
import com.tap.fooddelivery.dao.OrderHistoryDao;
import com.tap.fooddelivery.model.OrderHistory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderHistoryDaoImpl implements OrderHistoryDao {

    private static final String INSERT_QUERY = "INSERT INTO OrderHistory (orderId, userId, total, status, orderDateTime) VALUES (?, ?, ?, ?, ?)";
    private static final String FETCH_BY_USER_QUERY = "SELECT * FROM OrderHistory WHERE userId = ?";

    @Override
    public void addOrderHistory(OrderHistory history) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(INSERT_QUERY)) {
            
            pstmt.setInt(1, history.getOrderId());
            pstmt.setInt(2, history.getUserId());
            pstmt.setFloat(3, history.getTotalAmount());
            pstmt.setString(4, history.getStatus());
            pstmt.setTimestamp(5, history.getOrderDate());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<OrderHistory> getOrderHistoryByUser(int userId) {
        List<OrderHistory> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(FETCH_BY_USER_QUERY)) {
            
            pstmt.setInt(1, userId);
            try (ResultSet res = pstmt.executeQuery()) {
                while (res.next()) {
                    int id = res.getInt("orderHistoryId");
                    int orderId = res.getInt("orderId");
                    float total = res.getFloat("total");
                    String status = res.getString("status");
                    Timestamp date = res.getTimestamp("orderDateTime");
                    
                    list.add(new OrderHistory(id, orderId, userId, total, status, date));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
