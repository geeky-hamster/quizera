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
import java.text.SimpleDateFormat;

public class ManageUsersController {

    @FXML private Label totalUsersLabel;
    @FXML private Label regularUsersLabel;
    @FXML private Label adminUsersLabel;
    @FXML private ComboBox<String> roleFilterCombo;
    @FXML private VBox usersContainer;
    @FXML private Label messageLabel;
    @FXML private Button backButton;

    @FXML
    public void initialize() {
        roleFilterCombo.getItems().addAll("admin", "user");
        loadStatistics();
        loadUsers();
    }

    private void loadStatistics() {
        String query = "SELECT role, COUNT(*) as count FROM users GROUP BY role";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            int total = 0;
            int regular = 0;
            int admins = 0;

            while (rs.next()) {
                String role = rs.getString("role");
                int count = rs.getInt("count");
                total += count;

                if ("admin".equals(role)) {
                    admins = count;
                } else {
                    regular = count;
                }
            }

            totalUsersLabel.setText(String.valueOf(total));
            regularUsersLabel.setText(String.valueOf(regular));
            adminUsersLabel.setText(String.valueOf(admins));

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading statistics: " + e.getMessage(), "red");
        }
    }

    private void loadUsers() {
        String query = "SELECT id, username, email, role, created_at FROM users ";

        String roleFilter = roleFilterCombo.getValue();
        if (roleFilter != null) {
            query += "WHERE role = ? ";
        }

        query += "ORDER BY created_at DESC";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            if (roleFilter != null) {
                stmt.setString(1, roleFilter);
            }

            ResultSet rs = stmt.executeQuery();
            usersContainer.getChildren().clear();

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");

            while (rs.next()) {
                int id = rs.getInt("id");
                String username = rs.getString("username");
                String email = rs.getString("email");
                String role = rs.getString("role");
                String createdAt = dateFormat.format(rs.getTimestamp("created_at"));

                VBox userCard = createUserCard(id, username, email, role, createdAt);
                usersContainer.getChildren().add(userCard);
            }

            if (usersContainer.getChildren().isEmpty()) {
                Label noUsers = new Label("No users found.");
                noUsers.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");
                usersContainer.getChildren().add(noUsers);
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading users: " + e.getMessage(), "red");
        }
    }

    private VBox createUserCard(int id, String username, String email, String role, String createdAt) {
        VBox card = new VBox(10);
        card.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-padding: 15; " +
                     "-fx-background-color: white; -fx-background-radius: 5;");

        HBox headerBox = new HBox(20);
        headerBox.setStyle("-fx-alignment: center-left;");

        Label usernameLabel = new Label(username);
        usernameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label roleLabel = new Label(role.toUpperCase());
        String roleColor = role.equals("admin") ? "#e74c3c" : "#3498db";
        roleLabel.setStyle("-fx-background-color: " + roleColor + 
                          "; -fx-text-fill: white; -fx-padding: 5 10; -fx-background-radius: 5;");

        headerBox.getChildren().addAll(usernameLabel, roleLabel);

        Label emailLabel = new Label("Email: " + email);
        emailLabel.setStyle("-fx-text-fill: #34495e; -fx-font-size: 14px;");

        Label dateLabel = new Label("Joined: " + createdAt);
        dateLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");

        HBox buttonBox = new HBox(10);
        
        Button viewAttemptsBtn = new Button("View Quiz History");
        viewAttemptsBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        viewAttemptsBtn.setOnAction(e -> viewUserAttempts(id, username));

        Button deleteBtn = new Button("Delete User");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteBtn.setOnAction(e -> handleDeleteUser(id, username, role));

        buttonBox.getChildren().addAll(viewAttemptsBtn, deleteBtn);

        card.getChildren().addAll(headerBox, emailLabel, dateLabel, buttonBox);
        return card;
    }

    private void viewUserAttempts(int userId, String username) {
        String query = "SELECT COUNT(*) as total, AVG(score) as avg_score FROM quiz_attempts " +
                      "WHERE user_id = ? AND score IS NOT NULL";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total");
                double avgScore = rs.getDouble("avg_score");

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Quiz History - " + username);
                alert.setHeaderText("Quiz Attempts: " + total);
                alert.setContentText(String.format("Average Score: %.1f%%", avgScore));
                alert.showAndWait();
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading user attempts: " + e.getMessage(), "red");
        }
    }

    private void handleDeleteUser(int id, String username, String role) {
        if ("admin".equals(role)) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Cannot Delete");
            alert.setHeaderText("Cannot delete admin users");
            alert.setContentText("Admin users cannot be deleted from this interface for security reasons.");
            alert.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete User");
        confirm.setHeaderText("Are you sure you want to delete this user?");
        confirm.setContentText("User: " + username + "\nThis will also delete all their quiz attempts!");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            try (Connection conn = DBConnection.connect()) {
                // Delete user's attempts first (foreign key constraint)
                String deleteAttempts = "DELETE FROM quiz_attempts WHERE user_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(deleteAttempts)) {
                    stmt.setInt(1, id);
                    stmt.executeUpdate();
                }

                // Delete user
                String deleteUser = "DELETE FROM users WHERE id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(deleteUser)) {
                    stmt.setInt(1, id);
                    stmt.executeUpdate();
                }

                showMessage("User deleted successfully!", "green");
                loadStatistics();
                loadUsers();

            } catch (Exception e) {
                e.printStackTrace();
                showMessage("Error deleting user: " + e.getMessage(), "red");
            }
        }
    }

    @FXML
    private void handleFilter() {
        loadUsers();
    }

    @FXML
    private void handleClearFilter() {
        roleFilterCombo.setValue(null);
        loadUsers();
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
