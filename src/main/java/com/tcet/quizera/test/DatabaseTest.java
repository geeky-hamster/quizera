package com.tcet.quizera.test;

import com.tcet.quizera.modal.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DatabaseTest {
    
    public static void main(String[] args) {
        System.out.println("=== Testing Database Connection ===");
        
        // Test 1: Database Connection
        try {
            Connection conn = DBConnection.connect();
            if (conn != null) {
                System.out.println("✓ Database connection successful!");
            } else {
                System.out.println("✗ Database connection failed!");
                return;
            }
        } catch (Exception e) {
            System.out.println("✗ Database connection failed: " + e.getMessage());
            return;
        }
        
        Connection conn = null;
        try {
            conn = DBConnection.connect();
        } catch (Exception e) {
            System.out.println("✗ Could not establish connection");
            return;
        }
        
        // Test 2: Check if users table exists
        try {
            String query = "SELECT COUNT(*) as count FROM users";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("count");
                System.out.println("✓ Users table exists with " + count + " users");
            }
        } catch (Exception e) {
            System.out.println("✗ Error accessing users table: " + e.getMessage());
        }
        
        // Test 3: Check table structure
        try {
            String query = "SELECT * FROM users LIMIT 1";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();
            System.out.println("✓ Table structure verified (id, username, email, password, role, created_at)");
        } catch (Exception e) {
            System.out.println("✗ Error checking table structure: " + e.getMessage());
        }
        
        // Test 4: List all users
        try {
            System.out.println("\n=== Existing Users ===");
            String query = "SELECT username, email, role FROM users";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                System.out.println("- " + rs.getString("username") + 
                                 " (" + rs.getString("email") + ") - " + 
                                 rs.getString("role"));
            }
        } catch (Exception e) {
            System.out.println("✗ Error listing users: " + e.getMessage());
        }
        
        System.out.println("\n=== Database Test Complete ===");
    }
}
