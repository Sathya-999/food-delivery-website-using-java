package com.tap.fooddelivery.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.tap.fooddelivery.config.DBConnection;
import com.tap.fooddelivery.dao.MenuDao;
import com.tap.fooddelivery.model.Menu;

public class MenuDaoImpl implements MenuDao {

    private static final String INSERT_QUERY = "INSERT INTO Menu (restaurantId, itemName, category, price, availability, spiceLevel, description, imagePath) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String FETCH_BY_RES_ID_QUERY = "SELECT * FROM Menu WHERE restaurantId = ?";
    private static final String FETCH_BY_ID_QUERY = "SELECT * FROM Menu WHERE menuId = ?";
    // Excluding description/imagePath from legacy table map if they don't exist, but I added them to model.
    // Legacy INSERT used: restaurantId, itemName, category, price, availability, spiceLevel.
    // I will stick to legacy columns for INSERT to avoid SQL errors.
    
    private static final String LEGACY_INSERT_QUERY = "INSERT INTO Menu (restaurantId, itemName, category, price, availability, spiceLevel) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE_QUERY = "UPDATE Menu SET restaurantId = ?, itemName = ?, category = ?, price = ?, availability = ?, spiceLevel = ? WHERE menuId = ?";
    private static final String DELETE_QUERY = "DELETE FROM Menu WHERE menuId = ?";

    @Override
    public int addMenu(Menu menu) {
         try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(LEGACY_INSERT_QUERY, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, menu.getRestaurantId());
            pstmt.setString(2, menu.getItemName());
            pstmt.setString(3, menu.getCategory());
            pstmt.setFloat(4, menu.getPrice());
            pstmt.setBoolean(5, menu.isAvailable());
            pstmt.setString(6, menu.getSpiceLevel());
            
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
    public Menu getMenu(int menuId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(FETCH_BY_ID_QUERY)) {
            
            pstmt.setInt(1, menuId);
            try (ResultSet res = pstmt.executeQuery()) {
                if (res.next()) {
                    return mapResultSetToMenu(res);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Menu> getAllMenusByRestaurant(int restaurantId) {
        List<Menu> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(FETCH_BY_RES_ID_QUERY)) {
            
            pstmt.setInt(1, restaurantId);
            try (ResultSet res = pstmt.executeQuery()) {
                 while (res.next()) {
                    list.add(mapResultSetToMenu(res));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public void updateMenu(Menu menu) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(UPDATE_QUERY)) {
            
            pstmt.setInt(1, menu.getRestaurantId());
            pstmt.setString(2, menu.getItemName());
            pstmt.setString(3, menu.getCategory());
            pstmt.setFloat(4, menu.getPrice());
            pstmt.setBoolean(5, menu.isAvailable());
            pstmt.setString(6, menu.getSpiceLevel());
            pstmt.setInt(7, menu.getMenuId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteMenu(int menuId) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(DELETE_QUERY)) {
            
            pstmt.setInt(1, menuId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public List<Menu> getAllMenuItems() {
        List<Menu> list = new ArrayList<>();
        String query = "SELECT * FROM Menu";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pstmt = con.prepareStatement(query);
             ResultSet res = pstmt.executeQuery()) {
            while (res.next()) {
                list.add(mapResultSetToMenu(res));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Menu mapResultSetToMenu(ResultSet res) throws SQLException {
        int id = res.getInt("menuId");
        int resId = res.getInt("restaurantId");
        String name = res.getString("itemName");
        String cat = res.getString("category");
        float price = res.getFloat("price");
        boolean avail = res.getBoolean("availability");
        String spice = res.getString("spiceLevel");
        
        String img = null;
        try { img = res.getString("imagePath"); } catch(SQLException e) {}
        
        String desc = null;
        try { desc = res.getString("description"); } catch(SQLException e) {}

        return new Menu(id, resId, name, cat, price, avail, spice, img, desc);
    }
}
