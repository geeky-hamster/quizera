package com.tcet.quizera.controller;

import com.tcet.quizera.modal.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ManageCategoriesController {

    @FXML private TextField categoryNameField;
    @FXML private Label messageLabel;
    @FXML private Button backButton;
    @FXML private VBox categoriesContainer;

    @FXML
    public void initialize() {
        loadCategories();
    }

    private void loadCategories() {
        String query = "SELECT c.id, c.name, COUNT(q.id) as question_count FROM categories c " +
                      "LEFT JOIN questions q ON c.id = q.category_id " +
                      "GROUP BY c.id, c.name ORDER BY c.name";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            categoriesContainer.getChildren().clear();

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int questionCount = rs.getInt("question_count");

                VBox categoryCard = createCategoryCard(id, name, questionCount);
                categoriesContainer.getChildren().add(categoryCard);
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading categories: " + e.getMessage(), "red");
        }
    }

    private VBox createCategoryCard(int id, String name, int questionCount) {
        VBox card = new VBox(8);
        card.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-padding: 15; " +
                     "-fx-background-color: white; -fx-background-radius: 5;");

        HBox headerBox = new HBox(20);
        headerBox.setStyle("-fx-alignment: center-left;");

        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label countLabel = new Label(questionCount + " questions");
        countLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        Button deleteButton = new Button("Delete");
        deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> handleDeleteCategory(id, name, questionCount));

        headerBox.getChildren().addAll(nameLabel, countLabel);
        
        HBox.setHgrow(nameLabel, javafx.scene.layout.Priority.ALWAYS);

        card.getChildren().addAll(headerBox, deleteButton);
        return card;
    }

    @FXML
    private void handleAddCategory() {
        String categoryName = categoryNameField.getText().trim();

        if (categoryName.isEmpty()) {
            showMessage("Please enter a category name!", "red");
            return;
        }

        // Check if category already exists
        String checkQuery = "SELECT COUNT(*) as count FROM categories WHERE name = ?";
        
        try (Connection conn = DBConnection.connect();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {

            checkStmt.setString(1, categoryName);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt("count") > 0) {
                showMessage("Category already exists!", "red");
                return;
            }

            // Insert new category
            String insertQuery = "INSERT INTO categories (name) VALUES (?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setString(1, categoryName);
                insertStmt.executeUpdate();

                showMessage("Category added successfully!", "green");
                categoryNameField.clear();
                loadCategories();
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error adding category: " + e.getMessage(), "red");
        }
    }

    private void handleDeleteCategory(int id, String name, int questionCount) {
        if (questionCount > 0) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Cannot Delete");
            alert.setHeaderText("Category has questions");
            alert.setContentText("This category has " + questionCount + " questions. Please delete all questions first.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Category");
        confirm.setHeaderText("Are you sure you want to delete this category?");
        confirm.setContentText("Category: " + name);

        if (confirm.showAndWait().get() == ButtonType.OK) {
            String query = "DELETE FROM categories WHERE id = ?";

            try (Connection conn = DBConnection.connect();
                 PreparedStatement stmt = conn.prepareStatement(query)) {

                stmt.setInt(1, id);
                stmt.executeUpdate();

                showMessage("Category deleted successfully!", "green");
                loadCategories();

            } catch (Exception e) {
                e.printStackTrace();
                showMessage("Error deleting category: " + e.getMessage(), "red");
            }
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/AdminDashboard.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Admin Dashboard");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showMessage(String message, String color) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: " + color + ";");
    }
}
