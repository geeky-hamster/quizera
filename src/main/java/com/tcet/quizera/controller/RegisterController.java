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

public class RegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private void handleRegister() {
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();

        // Validation
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please fill all fields!");
            messageLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // Check if user exists
        String checkQuery = "SELECT * FROM users WHERE username = ? OR email = ?";
        try (Connection conn = DBConnection.connect();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {

            checkStmt.setString(1, username);
            checkStmt.setString(2, email);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                messageLabel.setText("Username or email already exists!");
                messageLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            // Insert new user
            String insertQuery = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, email);
                insertStmt.setString(3, password);
                insertStmt.setString(4, "user");

                int rowsAffected = insertStmt.executeUpdate();
                if (rowsAffected > 0) {
                    messageLabel.setText("Registration Successful!");
                    messageLabel.setStyle("-fx-text-fill: green;");

                    // Navigate to login after 1 second
                    new Thread(() -> {
                        try {
                            Thread.sleep(1000);
                            javafx.application.Platform.runLater(this::navigateToLogin);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }).start();
                } else {
                    messageLabel.setText("Registration failed. Please try again!");
                    messageLabel.setStyle("-fx-text-fill: red;");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Database Error!");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void navigateToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/Login.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Login");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Navigation Error!");
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }
}
