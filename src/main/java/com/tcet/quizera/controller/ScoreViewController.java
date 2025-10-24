package com.tcet.quizera.controller;

import com.tcet.quizera.modal.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ScoreViewController {

    @FXML
    private Label scoreLabel;

    @FXML
    private Label percentageLabel;

    @FXML
    private Label correctLabel;

    @FXML
    private Label wrongLabel;

    @FXML
    private Label totalLabel;

    @FXML
    private Label messageLabel;

    private int userId;
    private String username;

    public void setScoreData(int correct, int total, int userId) {
        this.userId = userId;
        loadUsername();

        int wrong = total - correct;
        double percentage = (correct * 100.0) / total;

        scoreLabel.setText(correct + "/" + total);
        percentageLabel.setText(String.format("%.1f%%", percentage));
        correctLabel.setText(String.valueOf(correct));
        wrongLabel.setText(String.valueOf(wrong));
        totalLabel.setText(String.valueOf(total));

        // Customize message based on performance
        if (percentage >= 80) {
            messageLabel.setText("Excellent! You did great! 🎉");
            messageLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #27ae60;");
        } else if (percentage >= 60) {
            messageLabel.setText("Good job! Keep practicing! 👍");
            messageLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #3498db;");
        } else {
            messageLabel.setText("Keep trying! Practice makes perfect! 💪");
            messageLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #e67e22;");
        }
    }

    private void loadUsername() {
        String query = "SELECT username FROM users WHERE id = ?";
        
        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                username = rs.getString("username");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            username = "User";
        }
    }

    @FXML
    private void backToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/UserDashboard.fxml"));
            Scene scene = new Scene(loader.load());
            
            UserDashboardController controller = loader.getController();
            controller.setUserData(userId, username);
            
            Stage stage = (Stage) scoreLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Dashboard");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void viewDetails() {
        messageLabel.setText("Detailed results view - Coming soon!");
        messageLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #3498db;");
    }
}
