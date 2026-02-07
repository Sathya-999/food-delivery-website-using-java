package com.tap.fooddelivery.dao.impl;

import com.tap.fooddelivery.config.DBConnection;
import com.tap.fooddelivery.dao.UserDao;
import com.tap.fooddelivery.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl implements UserDao {

    private static final String INSERT_QUERY = "INSERT INTO `user` (username, email, pwd, mobile) VALUES (?, ?, ?, ?)";
    private static final String FETCH_ALL_QUERY = "SELECT * FROM `user`";
    private static final String FETCH_BY_EMAIL_QUERY = "SELECT * FROM `user` WHERE email = ?";
    private static final String FETCH_BY_MOBILE_QUERY = "SELECT * FROM `user` WHERE mobile = ?";
    private static final String UPDATE_QUERY = "UPDATE `user` SET username = ? WHERE userid = ?";
    private static final String DELETE_QUERY = "DELETE FROM `user` WHERE userid = ?";
    private static final String INSERT_USER_NO_PWD = "INSERT INTO `user` (username, email, mobile) VALUES (?, ?, ?)";
    private static final String UPDATE_PWD_QUERY = "UPDATE `user` SET pwd = ? WHERE userid = ?";

    @Override
    public void updatePassword(int userId, String password) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(UPDATE_PWD_QUERY)) {

            pstmt.setString(1, password);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void insert(User user) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(INSERT_QUERY)) {
             
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setLong(4, user.getMobile());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<User> fetchAll() {
        List<User> userList = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(FETCH_ALL_QUERY)) {

            while (rs.next()) {
                userList.add(extractUserFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return userList;
    }

    @Override
    public User fetchByEmail(String email) {
        User user = null;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(FETCH_BY_EMAIL_QUERY)) {

            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    user = extractUserFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return user;
    }

    @Override
    public User fetchByMobile(long mobile) {
        User user = null;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(FETCH_BY_MOBILE_QUERY)) {

            pstmt.setLong(1, mobile);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    user = extractUserFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return user;
    }

    @Override
    public void update(User user) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(UPDATE_QUERY)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setInt(2, user.getUserId());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int userId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(DELETE_QUERY)) {

            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public int insertUser(String name, String email, String mobileStr) {
        int userId = 0;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(INSERT_USER_NO_PWD, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setLong(3, Long.parseLong(mobileStr));
            
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        userId = rs.getInt(1);
                    }
                }
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }
        return userId;
    }

    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("userid"),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("pwd"),
            rs.getLong("mobile")
        );
    }
}
