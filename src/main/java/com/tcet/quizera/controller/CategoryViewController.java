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

public class CategoryViewController {

    @FXML
    private Label categoryNameLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private VBox quizzesContainer;

    @FXML
    private Button logoutButton;

    private int categoryId;
    private String categoryName;
    private int userId;
    private String username;

    public void setCategoryData(int categoryId, String categoryName, int userId, String username) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.userId = userId;
        this.username = username;
        
        categoryNameLabel.setText(categoryName);
        loadQuizzes();
    }

    private void loadQuizzes() {
        String query = "SELECT difficulty, COUNT(*) as count FROM questions WHERE category_id = ? GROUP BY difficulty";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, categoryId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String difficulty = rs.getString("difficulty");
                int questionCount = rs.getInt("count");

                if (questionCount >= 10) {
                    HBox quizCard = createQuizCard(difficulty, questionCount);
                    quizzesContainer.getChildren().add(quizCard);
                }
            }

            if (quizzesContainer.getChildren().isEmpty()) {
                Label noQuiz = new Label("No quizzes available for this category yet.");
                noQuiz.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");
                quizzesContainer.getChildren().add(noQuiz);
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error loading quizzes: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private HBox createQuizCard(String difficulty, int questionCount) {
        HBox card = new HBox(20);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 20; -fx-background-radius: 8;");
        card.setPrefHeight(80);

        VBox infoBox = new VBox(5);
        Label titleLabel = new Label(categoryName + " - " + difficulty);
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label detailsLabel = new Label("10 Questions • " + difficulty + " Level");
        detailsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        infoBox.getChildren().addAll(titleLabel, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button startButton = new Button("Start Quiz");
        startButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 30;");
        startButton.setOnAction(e -> startQuiz(difficulty));

        card.getChildren().addAll(infoBox, spacer, startButton);

        return card;
    }

    private void startQuiz(String difficulty) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/QuizView.fxml"));
            Scene scene = new Scene(loader.load());
            
            QuizViewController controller = loader.getController();
            controller.setQuizData(categoryId, difficulty, userId);
            
            Stage stage = (Stage) quizzesContainer.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Quiz");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error starting quiz: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/UserDashboard.fxml"));
            Scene scene = new Scene(loader.load());
            
            UserDashboardController controller = loader.getController();
            controller.setUserData(userId, username);
            
            Stage stage = (Stage) categoryNameLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Dashboard");
        } catch (Exception e) {
            e.printStackTrace();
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
