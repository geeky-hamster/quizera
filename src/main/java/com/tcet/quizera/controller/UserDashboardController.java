package com.tcet.quizera.controller;

import com.tcet.quizera.modal.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDashboardController {

    @FXML
    private Label userNameLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private TextField searchField;

    @FXML
    private GridPane categoriesGrid;

    @FXML
    private Button logoutButton;

    private int userId;
    private String username;

    public void initialize() {
        loadCategories();
    }

    public void setUserData(int userId, String username) {
        this.userId = userId;
        this.username = username;
        userNameLabel.setText("Welcome, " + username + "!");
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    private void loadCategories() {
        String query = "SELECT * FROM categories ORDER BY name";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();
            
            int col = 0;
            int row = 0;

            while (rs.next()) {
                int categoryId = rs.getInt("id");
                String categoryName = rs.getString("name");

                // Create category card
                VBox categoryCard = createCategoryCard(categoryId, categoryName);
                
                categoriesGrid.add(categoryCard, col, row);
                
                col++;
                if (col == 3) { // 3 columns
                    col = 0;
                    row++;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error loading categories: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private VBox createCategoryCard(int categoryId, String categoryName) {
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: #3498db; -fx-padding: 30; -fx-background-radius: 10; -fx-cursor: hand;");
        card.setPrefWidth(250);
        card.setPrefHeight(150);

        Label nameLabel = new Label(categoryName);
        nameLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");

        // Count quizzes in this category
        int quizCount = getQuizCount(categoryId);
        Label countLabel = new Label(quizCount + " quizzes available");
        countLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #ecf0f1;");

        card.getChildren().addAll(nameLabel, countLabel);

        // Click handler
        card.setOnMouseClicked(e -> openCategory(categoryId, categoryName));

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #2980b9; -fx-padding: 30; -fx-background-radius: 10; -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: #3498db; -fx-padding: 30; -fx-background-radius: 10; -fx-cursor: hand;"));

        return card;
    }

    private int getQuizCount(int categoryId) {
        String query = "SELECT COUNT(*) as count FROM questions WHERE category_id = ?";
        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, categoryId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count") / 10; // Assuming 10 questions per quiz
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    private void openCategory(int categoryId, String categoryName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/CategoryView.fxml"));
            Scene scene = new Scene(loader.load());
            
            CategoryViewController controller = loader.getController();
            controller.setCategoryData(categoryId, categoryName, userId, username);
            
            Stage stage = (Stage) categoriesGrid.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - " + categoryName);
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error opening category: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/Login.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewResults() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/ViewResults.fxml"));
            Scene scene = new Scene(loader.load());
            
            ViewResultsController controller = loader.getController();
            controller.setUserId(userId);
            
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - My Results");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error opening results: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }
}
