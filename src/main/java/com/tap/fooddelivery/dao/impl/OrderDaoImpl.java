package com.tap.fooddelivery.dao.impl;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.tap.fooddelivery.config.DBConnection;
import com.tap.fooddelivery.dao.OrderDao;
import com.tap.fooddelivery.model.Order;

public class OrderDaoImpl implements OrderDao {
    
    public OrderDaoImpl() {
        // Auto-migration for development convenience
        ensureSchema();
    }

    private void ensurePaymentTable(Connection con) throws SQLException {
        try (Statement stmt = con.createStatement()) {
            // Create Payments table if not exists (Transaction Log)
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS payments (" +
                    "paymentId VARCHAR(100) PRIMARY KEY, " +
                    "userId INT, " +
                    "amount DECIMAL(10,2), " +
                    "status VARCHAR(50), " +
                    "provider VARCHAR(50), " +
                    "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")");
        }
    }

    @Override
    public boolean placeOrder(Order order, com.tap.fooddelivery.model.Cart cart, String paymentId, String paymentStatus) {
        Connection con = null;
        PreparedStatement pstmtPayment = null;
        PreparedStatement pstmtOrder = null;
        PreparedStatement pstmtItem = null;

        try {
            con = DBConnection.getConnection();
            
            // Ensure table exists before transaction to avoid implicit commit during DDL
            ensurePaymentTable(con);

            // Start Transaction
            con.setAutoCommit(false);

            // 1. Record Payment
            if (paymentId != null) {
                String insertPayment = "INSERT INTO payments (paymentId, userId, amount, status, provider) VALUES (?, ?, ?, ?, ?)";
                pstmtPayment = con.prepareStatement(insertPayment);
                pstmtPayment.setString(1, paymentId);
                pstmtPayment.setInt(2, order.getUserId());
                pstmtPayment.setFloat(3, order.getTotalAmount());
                pstmtPayment.setString(4, paymentStatus); // "Success"
                pstmtPayment.setString(5, "Razorpay");
                pstmtPayment.executeUpdate();
            }

            // 2. Insert Order
            // Reuse logic from addOrder but on this connection
            String insertOrder = (order.getTransactionId() != null && !order.getTransactionId().isEmpty()) ? INSERT_QUERY_MODERN : INSERT_QUERY;
            pstmtOrder = con.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS);
            
            pstmtOrder.setInt(1, order.getUserId());
            pstmtOrder.setInt(2, order.getRestaurantId());
            pstmtOrder.setInt(3, order.getMenuId());
            pstmtOrder.setInt(4, order.getQuantity());
            pstmtOrder.setFloat(5, order.getTotalAmount());
            pstmtOrder.setString(6, order.getPaymentMode());
            pstmtOrder.setString(7, order.getStatus());
            if (order.getTransactionId() != null && !order.getTransactionId().isEmpty()) {
                pstmtOrder.setString(8, order.getTransactionId());
            }

            int affectedRows = pstmtOrder.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating order failed, no rows affected.");
            }

            try (ResultSet generatedKeys = pstmtOrder.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int orderId = generatedKeys.getInt(1);
                    
                    // 3. Insert Order Items
                    String insertItem = "INSERT INTO orderitems (orderId, menuId, quantity, itemTotal) VALUES (?, ?, ?, ?)";
                    pstmtItem = con.prepareStatement(insertItem);
                    
                    for (com.tap.fooddelivery.model.CartItem item : cart.getItems().values()) {
                        pstmtItem.setInt(1, orderId);
                        pstmtItem.setInt(2, item.getItemId());
                        pstmtItem.setInt(3, item.getQuantity());
                        pstmtItem.setBigDecimal(4, java.math.BigDecimal.valueOf(item.getPrice() * item.getQuantity()));
                        pstmtItem.addBatch();
                    }
                    pstmtItem.executeBatch();
                    
                    // Allow caller to know the ID
                    order.setOrderId(orderId);
                } else {
                    throw new SQLException("Creating order failed, no ID obtained.");
                }
            }

            // Commit Transaction
            con.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            if (con != null) {
                try {
                    System.err.println("Transaction Failed. Rolling back.");
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            try {
                if (pstmtItem != null) pstmtItem.close();
                if (pstmtOrder != null) pstmtOrder.close();
                if (pstmtPayment != null) pstmtPayment.close();
                if (con != null) con.setAutoCommit(true); // Reset
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    private void ensureSchema() {
        try (Connection con = DBConnection.getConnection()) {
            // First ensure payments table
            try { ensurePaymentTable(con); } catch (Exception e) {}
            
            DatabaseMetaData meta = con.getMetaData();
            ResultSet cols = meta.getColumns(null, null, "orders", "transactionId");
            if (!cols.next()) {
                // Try case sensitive just in case
                cols = meta.getColumns(null, null, "Orders", "transactionId");
            }
            
            if (!cols.next()) {
                try (Statement stmt = con.createStatement()) {
                    stmt.execute("ALTER TABLE Orders ADD COLUMN transactionId VARCHAR(100)");
                    System.out.println("Schema updated: Added transactionId to Orders table.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Legacy schema requires menuId/quantity in Orders table. 
    // We will default them to 0 if not provided or if using modern multi-item approach.
    private static final String INSERT_QUERY = "INSERT INTO Orders (userId, restaurantId, menuId, quantity, total, payment, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String INSERT_QUERY_MODERN = "INSERT INTO Orders (userId, restaurantId, menuId, quantity, total, payment, status, transactionId) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String FETCH_BY_ID_QUERY = "SELECT * FROM Orders WHERE orderId = ?";
    private static final String FETCH_BY_USER_QUERY = "SELECT * FROM Orders WHERE userId = ?";
    private static final String UPDATE_STATUS_QUERY = "UPDATE Orders SET status = ? WHERE orderId = ?";

    @Override
    public int addOrder(Order order) {
        String finalQuery = (order.getTransactionId() != null && !order.getTransactionId().isEmpty()) ? INSERT_QUERY_MODERN : INSERT_QUERY;
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(finalQuery, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, order.getUserId());
            pstmt.setInt(2, order.getRestaurantId());
            // Defaulting legacy fields to 0 since we use OrderItems for details now
            // Or if the order object has data (single item order), use it.
            // Using values populated in Controller to satisfy constraints
            pstmt.setInt(3, order.getMenuId()); 
            pstmt.setInt(4, order.getQuantity());
            pstmt.setFloat(5, order.getTotalAmount());
            pstmt.setString(6, order.getPaymentMode());
            pstmt.setString(7, order.getStatus());
            
            if (order.getTransactionId() != null && !order.getTransactionId().isEmpty()) {
                pstmt.setString(8, order.getTransactionId());
            }
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public Order getOrder(int orderId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(FETCH_BY_ID_QUERY)) {
            
            pstmt.setInt(1, orderId);
            try (ResultSet res = pstmt.executeQuery()) {
                if (res.next()) {
                    return mapResultSetToOrder(res);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Order> getAllOrdersByUser(int userId) {
        List<Order> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(FETCH_BY_USER_QUERY)) {
            
            pstmt.setInt(1, userId);
            try (ResultSet res = pstmt.executeQuery()) {
                while (res.next()) {
                    list.add(mapResultSetToOrder(res));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void updateOrderStatus(int orderId, String status) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(UPDATE_STATUS_QUERY)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Order mapResultSetToOrder(ResultSet res) throws SQLException {
        int orderId = res.getInt("orderId");
        int userId = res.getInt("userId");
        int restaurantId = res.getInt("restaurantId");
        float total = res.getFloat("total");
        String status = res.getString("status");
        String payment = res.getString("payment");
        Timestamp date = res.getTimestamp("orderDateTime");
        
        Order order = new Order(orderId, userId, restaurantId, total, status, payment, date);
        
        // Attempt to retrieve transactionId safely
        try {
            String txnId = res.getString("transactionId");
            if (txnId != null) {
                order.setTransactionId(txnId);
            }
        } catch (SQLException e) {
            // Column might not exist in old schema versions or cached result sets
            // Ignore to prevent breaking the app for basic views
        }
        
        return order;
    }
    
    @Override
    public boolean isTransactionIdUsed(String transactionId) {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            return false;
        }
        
        // Check in payments table
        String sql = "SELECT COUNT(*) FROM payments WHERE paymentId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, transactionId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Also check in orders table transactionId column
        String sql2 = "SELECT COUNT(*) FROM orders WHERE transactionId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql2)) {
            pstmt.setString(1, transactionId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            // transactionId column might not exist
        }
        
        return false;
    }
}
