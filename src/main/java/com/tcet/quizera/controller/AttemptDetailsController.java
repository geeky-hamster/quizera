package com.tcet.quizera.controller;

import com.tcet.quizera.modal.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.concurrent.TimeUnit;

public class AttemptDetailsController {

    @FXML private Label categoryLabel;
    @FXML private Label difficultyLabel;
    @FXML private Label scoreLabel;
    @FXML private Label percentageLabel;
    @FXML private Label dateLabel;
    @FXML private Label startTimeLabel;
    @FXML private Label endTimeLabel;
    @FXML private Label durationLabel;
    @FXML private Label correctCountLabel;
    @FXML private Label wrongCountLabel;
    @FXML private PieChart performanceChart;
    @FXML private VBox questionsContainer;
    @FXML private Label messageLabel;
    @FXML private Button backButton;

    private int attemptId;
    private int userId;

    public void setAttemptData(int attemptId, int userId) {
        this.attemptId = attemptId;
        this.userId = userId;
        loadAttemptDetails();
    }

    private void loadAttemptDetails() {
        String query = "SELECT qa.*, c.name as category_name " +
                      "FROM quiz_attempts qa " +
                      "JOIN categories c ON qa.category_id = c.id " +
                      "WHERE qa.id = ?";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, attemptId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String category = rs.getString("category_name");
                String difficulty = rs.getString("difficulty");
                int score = rs.getInt("score");
                int total = rs.getInt("total");
                java.sql.Timestamp started = rs.getTimestamp("started_at");
                java.sql.Timestamp completed = rs.getTimestamp("completed_at");

                double percentage = (score * 100.0) / total;
                int wrong = total - score;

                // Set labels
                categoryLabel.setText(category);
                difficultyLabel.setText(difficulty);
                scoreLabel.setText(score + "/" + total);
                percentageLabel.setText(String.format("%.1f%%", percentage));

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
                dateLabel.setText(dateFormat.format(completed));
                startTimeLabel.setText(dateFormat.format(started));
                endTimeLabel.setText(dateFormat.format(completed));

                // Calculate duration
                long duration = completed.getTime() - started.getTime();
                long minutes = TimeUnit.MILLISECONDS.toMinutes(duration);
                long seconds = TimeUnit.MILLISECONDS.toSeconds(duration) % 60;
                durationLabel.setText(String.format("%d min %d sec", minutes, seconds));

                correctCountLabel.setText(String.valueOf(score));
                wrongCountLabel.setText(String.valueOf(wrong));

                // Setup pie chart
                PieChart.Data correctData = new PieChart.Data("Correct (" + score + ")", score);
                PieChart.Data wrongData = new PieChart.Data("Wrong (" + wrong + ")", wrong);
                performanceChart.getData().addAll(correctData, wrongData);

                // Style pie chart
                performanceChart.setLegendVisible(true);
                performanceChart.setLabelsVisible(true);

                // Load question details
                loadQuestionDetails();
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading attempt details: " + e.getMessage(), "red");
        }
    }

    private void loadQuestionDetails() {
        String query = "SELECT aa.*, q.question_text, q.option_a, q.option_b, q.option_c, q.option_d, q.correct_option " +
                      "FROM attempt_answers aa " +
                      "JOIN questions q ON aa.question_id = q.id " +
                      "WHERE aa.attempt_id = ? " +
                      "ORDER BY aa.id";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, attemptId);
            ResultSet rs = stmt.executeQuery();

            int questionNumber = 1;
            while (rs.next()) {
                String questionText = rs.getString("question_text");
                String optionA = rs.getString("option_a");
                String optionB = rs.getString("option_b");
                String optionC = rs.getString("option_c");
                String optionD = rs.getString("option_d");
                String correctOption = rs.getString("correct_option");
                String selectedOption = rs.getString("selected_option");
                boolean isCorrect = rs.getBoolean("is_correct");

                VBox questionCard = createQuestionCard(questionNumber, questionText,
                        optionA, optionB, optionC, optionD,
                        correctOption, selectedOption, isCorrect);
                questionsContainer.getChildren().add(questionCard);
                questionNumber++;
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading question details: " + e.getMessage(), "red");
        }
    }

    private VBox createQuestionCard(int number, String question, 
                                    String optA, String optB, String optC, String optD,
                                    String correct, String selected, boolean isCorrect) {
        VBox card = new VBox(10);
        String borderColor = isCorrect ? "#27ae60" : "#e74c3c";
        card.setStyle("-fx-border-color: " + borderColor + "; -fx-border-width: 2; -fx-padding: 15; " +
                     "-fx-background-color: white; -fx-background-radius: 5;");

        // Header
        HBox header = new HBox(15);
        header.setStyle("-fx-alignment: center-left;");

        Label numberLabel = new Label("Q" + number);
        numberLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + 
                            (isCorrect ? "#27ae60" : "#e74c3c"));

        Label statusLabel = new Label(isCorrect ? "✓ CORRECT" : "✗ WRONG");
        statusLabel.setStyle("-fx-background-color: " + (isCorrect ? "#27ae60" : "#e74c3c") + 
                           "; -fx-text-fill: white; -fx-padding: 5 15; -fx-background-radius: 3; -fx-font-weight: bold;");

        header.getChildren().addAll(numberLabel, statusLabel);

        // Question
        Label questionLabel = new Label(question);
        questionLabel.setWrapText(true);
        questionLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        // Options
        VBox optionsBox = new VBox(5);
        optionsBox.getChildren().addAll(
                createOptionLabel("A", optA, correct.equals("A"), selected.equals("A")),
                createOptionLabel("B", optB, correct.equals("B"), selected.equals("B")),
                createOptionLabel("C", optC, correct.equals("C"), selected.equals("C")),
                createOptionLabel("D", optD, correct.equals("D"), selected.equals("D"))
        );

        card.getChildren().addAll(header, questionLabel, optionsBox);
        return card;
    }

    private HBox createOptionLabel(String option, String text, boolean isCorrect, boolean isSelected) {
        HBox box = new HBox(10);
        box.setStyle("-fx-alignment: center-left; -fx-padding: 8;");

        Label optionLabel = new Label(option + ")");
        optionLabel.setStyle("-fx-font-weight: bold; -fx-min-width: 25;");

        Label textLabel = new Label(text);
        textLabel.setWrapText(true);

        // Style based on correct/selected
        if (isCorrect) {
            box.setStyle("-fx-alignment: center-left; -fx-padding: 8; -fx-background-color: #d5f4e6; -fx-background-radius: 3;");
            optionLabel.setStyle("-fx-font-weight: bold; -fx-min-width: 25; -fx-text-fill: #27ae60;");
            Label correctIcon = new Label(" ✓ Correct Answer");
            correctIcon.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            box.getChildren().addAll(optionLabel, textLabel, correctIcon);
        } else if (isSelected) {
            box.setStyle("-fx-alignment: center-left; -fx-padding: 8; -fx-background-color: #fadbd8; -fx-background-radius: 3;");
            optionLabel.setStyle("-fx-font-weight: bold; -fx-min-width: 25; -fx-text-fill: #e74c3c;");
            Label wrongIcon = new Label(" ✗ Your Answer");
            wrongIcon.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            box.getChildren().addAll(optionLabel, textLabel, wrongIcon);
        } else {
            box.getChildren().addAll(optionLabel, textLabel);
        }

        return box;
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/ViewResults.fxml"));
            Scene scene = new Scene(loader.load());
            
            ViewResultsController controller = loader.getController();
            controller.setUserId(userId);
            
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - My Results");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showMessage(String message, String color) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: " + color + ";");
    }
}
