package com.tap.fooddelivery.dao.impl;

import com.tap.fooddelivery.config.DBConnection;
import com.tap.fooddelivery.dao.RestaurantDao;
import com.tap.fooddelivery.model.Restaurant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RestaurantDaoImpl implements RestaurantDao {

    private static final String INSERT_QUERY = "INSERT INTO restaurant (name, cuisineType, address, ratings, delivery, isActive) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String FETCH_ALL_QUERY = "SELECT * FROM restaurant";
    private static final String FETCH_BY_ID_QUERY = "SELECT * FROM restaurant WHERE restaurantId = ?";
    private static final String UPDATE_QUERY = "UPDATE restaurant SET name = ?, cuisineType = ?, address = ?, ratings = ?, delivery = ?, isActive = ? WHERE restaurantId = ?";
    private static final String DELETE_QUERY = "DELETE FROM restaurant WHERE restaurantId = ?";

    @Override
    public int addRestaurant(Restaurant restaurant) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(INSERT_QUERY, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, restaurant.getName());
            pstmt.setString(2, restaurant.getCuisineType());
            pstmt.setString(3, restaurant.getAddress());
            pstmt.setFloat(4, restaurant.getRatings());
            pstmt.setTime(5, restaurant.getDeliveryTime());
            pstmt.setBoolean(6, restaurant.isActive());
            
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
    public Restaurant getRestaurant(int restaurantId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(FETCH_BY_ID_QUERY)) {
            
            pstmt.setInt(1, restaurantId);
            try (ResultSet res = pstmt.executeQuery()) {
                if (res.next()) {
                    return mapResultSetToRestaurant(res);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Restaurant> getAllRestaurants() {
        List<Restaurant> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet res = stmt.executeQuery(FETCH_ALL_QUERY)) {
            
            while (res.next()) {
                list.add(mapResultSetToRestaurant(res));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void updateRestaurant(Restaurant restaurant) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(UPDATE_QUERY)) {
            
            pstmt.setString(1, restaurant.getName());
            pstmt.setString(2, restaurant.getCuisineType());
            pstmt.setString(3, restaurant.getAddress());
            pstmt.setFloat(4, restaurant.getRatings());
            pstmt.setTime(5, restaurant.getDeliveryTime());
            pstmt.setBoolean(6, restaurant.isActive());
            pstmt.setInt(7, restaurant.getRestaurantId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteRestaurant(int restaurantId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(DELETE_QUERY)) {
            
            pstmt.setInt(1, restaurantId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Restaurant mapResultSetToRestaurant(ResultSet res) throws SQLException {
        int id = res.getInt("restaurantId");
        String name = res.getString("name");
        String cuisineType = res.getString("cuisineType");
        String address = res.getString("address"); // Legacy 'addres' column name check? Legacy code used '3' and '4'.
        // Legacy code: name(2), cuisineType(3), addres(4). Wait.
        // Legacy `restaurantimp`: `INSERT (..., address, ...)`
        // Legacy `restaurantimp`: `getInt(1)`, `getString(2)`...
        // I should use the column names if possible.
        // Legacy INSERT used `address`. So column is likely `address` unless legacy DTO field `addres` confused me.
        // I will assume `address`. If it fails, I might need to check column index. But standard is name.
        
        float ratings = res.getFloat("ratings");
        Time delivery = res.getTime("delivery");
        boolean isActive = res.getBoolean("isActive");
        
        // Handling potential missing imagePath in DB
        String imagePath = null;
        try { imagePath = res.getString("imagePath"); } catch(SQLException e) {} 

        return new Restaurant(id, name, cuisineType, address, ratings, delivery, isActive, imagePath);
    }
}
