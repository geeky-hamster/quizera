package com.tcet.quizera.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class AdminDashboardController {

    @FXML
    private Label messageLabel;

    @FXML
    private StackPane contentArea;

    @FXML
    private Button logoutButton;

    @FXML
    private void showStatistics() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/AdminStats.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Statistics");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error loading statistics: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void showCategories() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/ManageCategories.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Manage Categories");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error loading categories management: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void showQuestions() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/ManageQuestions.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Manage Questions");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error loading questions management: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void showUsers() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/ManageUsers.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Manage Users");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error loading users management: " + e.getMessage());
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
}
