package com.tcet.quizera.controller;

import com.tcet.quizera.modal.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password!");
            return;
        }

        String query = "SELECT * FROM users WHERE (username = ? OR email = ?) AND password = ?";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, username); // Allow login with email or username
            stmt.setString(3, password);

            ResultSet rs = stmt.executeQuery();
            if(rs.next()) {
                messageLabel.setText("Login Successful!");
                messageLabel.setStyle("-fx-text-fill: green;");

                // Get user details
                int userId = rs.getInt("id");
                String loggedInUsername = rs.getString("username");
                String role = rs.getString("role");

                // Load appropriate dashboard based on role
                if ("admin".equals(role)) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/AdminDashboard.fxml"));
                    Scene scene = new Scene(loader.load());
                    Stage stage = (Stage) usernameField.getScene().getWindow();
                    stage.setScene(scene);
                    stage.setTitle("Quizera - Admin Dashboard");
                } else {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/UserDashboard.fxml"));
                    Scene scene = new Scene(loader.load());
                    
                    UserDashboardController controller = loader.getController();
                    controller.setUserData(userId, loggedInUsername);
                    
                    Stage stage = (Stage) usernameField.getScene().getWindow();
                    stage.setScene(scene);
                    stage.setTitle("Quizera - Dashboard");
                }
            } else {
                messageLabel.setText("Invalid username or password!");
                messageLabel.setStyle("-fx-text-fill: red;");
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Database Error!");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void navigateToRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/Register.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Register");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Navigation Error!");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }
}
