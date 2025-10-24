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

public class ViewResultsController {

    @FXML private Label totalAttemptsLabel;
    @FXML private Label avgScoreLabel;
    @FXML private Label highScoreLabel;
    @FXML private ComboBox<String> categoryFilterCombo;
    @FXML private ComboBox<String> difficultyFilterCombo;
    @FXML private VBox resultsContainer;
    @FXML private Label messageLabel;
    @FXML private Button backButton;

    private int userId;

    @FXML
    public void initialize() {
        difficultyFilterCombo.getItems().addAll("EASY", "MEDIUM", "HARD");
        loadCategories();
    }

    public void setUserId(int userId) {
        this.userId = userId;
        loadStatistics();
        loadResults();
    }

    private void loadCategories() {
        String query = "SELECT name FROM categories ORDER BY name";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            categoryFilterCombo.getItems().clear();

            while (rs.next()) {
                categoryFilterCombo.getItems().add(rs.getString("name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadStatistics() {
        String query = "SELECT COUNT(*) as total, AVG(score) as avg_score, MAX(score) as max_score " +
                      "FROM quiz_attempts WHERE user_id = ? AND score IS NOT NULL";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total");
                double avgScore = rs.getDouble("avg_score");
                int maxScore = rs.getInt("max_score");

                totalAttemptsLabel.setText(String.valueOf(total));
                avgScoreLabel.setText(String.format("%.0f%%", avgScore));
                highScoreLabel.setText(maxScore + "%");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading statistics: " + e.getMessage(), "red");
        }
    }

    private void loadResults() {
        String query = "SELECT qa.id, c.name as category, qa.difficulty, qa.score, " +
                      "qa.started_at, qa.completed_at " +
                      "FROM quiz_attempts qa " +
                      "JOIN categories c ON qa.category_id = c.id " +
                      "WHERE qa.user_id = ? AND qa.score IS NOT NULL ";

        String categoryFilter = categoryFilterCombo.getValue();
        String difficultyFilter = difficultyFilterCombo.getValue();

        if (categoryFilter != null) {
            query += "AND c.name = ? ";
        }
        if (difficultyFilter != null) {
            query += "AND qa.difficulty = ? ";
        }

        query += "ORDER BY qa.completed_at DESC";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            int paramIndex = 1;
            stmt.setInt(paramIndex++, userId);

            if (categoryFilter != null) {
                stmt.setString(paramIndex++, categoryFilter);
            }
            if (difficultyFilter != null) {
                stmt.setString(paramIndex, difficultyFilter);
            }

            ResultSet rs = stmt.executeQuery();
            resultsContainer.getChildren().clear();

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

            while (rs.next()) {
                int attemptId = rs.getInt("id");
                String category = rs.getString("category");
                String difficulty = rs.getString("difficulty");
                int score = rs.getInt("score");
                String completedAt = dateFormat.format(rs.getTimestamp("completed_at"));

                VBox resultCard = createResultCard(attemptId, category, difficulty, score, completedAt);
                resultsContainer.getChildren().add(resultCard);
            }

            if (resultsContainer.getChildren().isEmpty()) {
                Label noResults = new Label("No quiz attempts found.");
                noResults.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");
                resultsContainer.getChildren().add(noResults);
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading results: " + e.getMessage(), "red");
        }
    }

    private VBox createResultCard(int attemptId, String category, String difficulty, int score, String completedAt) {
        VBox card = new VBox(10);
        card.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-padding: 15; " +
                     "-fx-background-color: white; -fx-background-radius: 5;");

        HBox headerBox = new HBox(20);
        headerBox.setStyle("-fx-alignment: center-left;");

        Label categoryLabel = new Label(category);
        categoryLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label difficultyLabel = new Label(difficulty);
        String difficultyColor = difficulty.equals("EASY") ? "#27ae60" :
                                 difficulty.equals("MEDIUM") ? "#f39c12" : "#e74c3c";
        difficultyLabel.setStyle("-fx-background-color: " + difficultyColor + 
                                "; -fx-text-fill: white; -fx-padding: 5 10; -fx-background-radius: 5;");

        Label scoreLabel = new Label(score + "%");
        String scoreColor = score >= 80 ? "#27ae60" : score >= 60 ? "#f39c12" : "#e74c3c";
        scoreLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + scoreColor + ";");

        headerBox.getChildren().addAll(categoryLabel, difficultyLabel, scoreLabel);

        Label dateLabel = new Label("Completed: " + completedAt);
        dateLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");

        Button viewDetailsBtn = new Button("View Details");
        viewDetailsBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        viewDetailsBtn.setOnAction(e -> viewAttemptDetails(attemptId));

        card.getChildren().addAll(headerBox, dateLabel, viewDetailsBtn);
        return card;
    }

    private void viewAttemptDetails(int attemptId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/AttemptDetails.fxml"));
            Scene scene = new Scene(loader.load());
            
            AttemptDetailsController controller = loader.getController();
            controller.setAttemptData(attemptId, userId);
            
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Attempt Details");
        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading details: " + e.getMessage(), "red");
        }
    }

    @FXML
    private void handleFilter() {
        loadResults();
    }

    @FXML
    private void handleClearFilter() {
        categoryFilterCombo.setValue(null);
        difficultyFilterCombo.setValue(null);
        loadResults();
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/UserDashboard.fxml"));
            Scene scene = new Scene(loader.load());
            UserDashboardController controller = loader.getController();
            controller.setUserId(userId);

            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Dashboard");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showMessage(String message, String color) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: " + color + ";");
    }
}
