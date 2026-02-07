package com.tap.fooddelivery;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

import com.tap.fooddelivery.config.DBConnection;

public class DbTestRunner {
    public static void main(String[] args) {
        System.out.println("Testing Database Connection...");
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("✓ Database connection successful!");
            System.out.println("Database: " + conn.getCatalog());
            
            DatabaseMetaData metaData = conn.getMetaData();
            System.out.println("\nChecking tables:");
            String[] types = {"TABLE"};
            ResultSet rs = metaData.getTables(null, null, "%", types);
            
            boolean tablesFound = false;
            while (rs.next()) {
                tablesFound = true;
                String tableName = rs.getString("TABLE_NAME");
                System.out.println("  - " + tableName);
            }
            
            if (!tablesFound) {
                System.out.println("⚠ WARNING: No tables found in database!");
                System.out.println("You may need to run database schema scripts.");
            }
            
        } catch (Exception e) {
            System.err.println("✗ Database connection failed!");
            e.printStackTrace();
        }
    }
}
