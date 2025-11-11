package com.tcet.quizera.controller;

import com.tcet.quizera.modal.DBConnection;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class QuizViewController {

    @FXML
    private Label questionNumberLabel;

    @FXML
    private Label timerLabel;

    @FXML
    private Label questionTextLabel;

    @FXML
    private Label difficultyLabel;

    @FXML
    private RadioButton optionA;

    @FXML
    private RadioButton optionB;

    @FXML
    private RadioButton optionC;

    @FXML
    private RadioButton optionD;

    @FXML
    private ToggleGroup optionsGroup;

    @FXML
    private Button previousButton;

    @FXML
    private Button nextButton;

    @FXML
    private Button submitButton;

    @FXML
    private Label messageLabel;

    private int categoryId;
    private String difficulty;
    private int userId;
    private int attemptId;

    private List<Question> questions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int[] userAnswers;
    
    private Timeline timer;
    private int secondsRemaining = 600; // 10 minutes

    public void initialize() {
        optionsGroup = new ToggleGroup();
        optionA.setToggleGroup(optionsGroup);
        optionB.setToggleGroup(optionsGroup);
        optionC.setToggleGroup(optionsGroup);
        optionD.setToggleGroup(optionsGroup);
    }

    public void setQuizData(int categoryId, String difficulty, int userId) {
        this.categoryId = categoryId;
        this.difficulty = difficulty;
        this.userId = userId;

        loadQuestions();
        createAttempt();
        startTimer();
        displayQuestion();
    }

    private void loadQuestions() {
        String query = "SELECT * FROM questions WHERE category_id = ? AND difficulty = ? ORDER BY RAND() LIMIT 10";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, categoryId);
            stmt.setString(2, difficulty);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Question q = new Question();
                q.id = rs.getInt("id");
                q.questionText = rs.getString("question_text");
                q.optionA = rs.getString("option_a");
                q.optionB = rs.getString("option_b");
                q.optionC = rs.getString("option_c");
                q.optionD = rs.getString("option_d");
                q.correctOption = rs.getString("correct_option");
                q.difficulty = rs.getString("difficulty");
                questions.add(q);
            }

            userAnswers = new int[questions.size()];
            for (int i = 0; i < userAnswers.length; i++) {
                userAnswers[i] = -1; // -1 means not answered
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error loading questions: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void createAttempt() {
        String query = "INSERT INTO quiz_attempts (user_id, category_id, difficulty, started_at) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, categoryId);
            stmt.setString(3, difficulty);
            stmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                attemptId = rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error creating attempt: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void startTimer() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            secondsRemaining--;
            updateTimerLabel();

            if (secondsRemaining <= 0) {
                timer.stop();
                submitQuiz();
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void updateTimerLabel() {
        int minutes = secondsRemaining / 60;
        int seconds = secondsRemaining % 60;
        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));

        if (secondsRemaining <= 60) {
            timerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: red;");
        }
    }

    private void displayQuestion() {
        if (questions.isEmpty() || currentQuestionIndex >= questions.size()) {
            return;
        }

        Question q = questions.get(currentQuestionIndex);

        questionNumberLabel.setText((currentQuestionIndex + 1) + "/" + questions.size());
        questionTextLabel.setText(q.questionText);
        difficultyLabel.setText("Difficulty: " + q.difficulty);

        optionA.setText(q.optionA);
        optionB.setText(q.optionB);
        optionC.setText(q.optionC);
        optionD.setText(q.optionD);

        // Restore previous answer if exists
        optionsGroup.selectToggle(null);
        if (userAnswers[currentQuestionIndex] != -1) {
            switch (userAnswers[currentQuestionIndex]) {
                case 0: optionsGroup.selectToggle(optionA); break;
                case 1: optionsGroup.selectToggle(optionB); break;
                case 2: optionsGroup.selectToggle(optionC); break;
                case 3: optionsGroup.selectToggle(optionD); break;
            }
        }

        // Update button visibility
        previousButton.setDisable(currentQuestionIndex == 0);
        nextButton.setVisible(currentQuestionIndex < questions.size() - 1);
        submitButton.setVisible(currentQuestionIndex == questions.size() - 1);

        messageLabel.setText("");
    }

    @FXML
    private void handlePrevious() {
        saveCurrentAnswer();
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--;
            displayQuestion();
        }
    }

    @FXML
    private void handleNext() {
        saveCurrentAnswer();
        if (currentQuestionIndex < questions.size() - 1) {
            currentQuestionIndex++;
            displayQuestion();
        }
    }

    private void saveCurrentAnswer() {
        Toggle selected = optionsGroup.getSelectedToggle();
        if (selected != null) {
            if (selected == optionA) userAnswers[currentQuestionIndex] = 0;
            else if (selected == optionB) userAnswers[currentQuestionIndex] = 1;
            else if (selected == optionC) userAnswers[currentQuestionIndex] = 2;
            else if (selected == optionD) userAnswers[currentQuestionIndex] = 3;
        }
    }

    @FXML
    private void handleSubmit() {
        saveCurrentAnswer();

        // Check if all questions are answered
        for (int answer : userAnswers) {
            if (answer == -1) {
                messageLabel.setText("Please answer all questions before submitting!");
                messageLabel.setStyle("-fx-text-fill: red;");
                return;
            }
        }

        // Confirm submission
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Submit Quiz");
        confirm.setHeaderText("Are you sure you want to submit?");
        confirm.setContentText("You cannot change your answers after submission.");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            timer.stop();
            submitQuiz();
        }
    }

    private void submitQuiz() {
        int correctCount = 0;

        try (Connection conn = DBConnection.connect()) {
            // Calculate score and save answers
            for (int i = 0; i < questions.size(); i++) {
                Question q = questions.get(i);
                int userAnswer = userAnswers[i];
                
                String selectedOption = "";
                switch (userAnswer) {
                    case 0: selectedOption = "A"; break;
                    case 1: selectedOption = "B"; break;
                    case 2: selectedOption = "C"; break;
                    case 3: selectedOption = "D"; break;
                }

                boolean isCorrect = selectedOption.equals(q.correctOption);
                if (isCorrect) correctCount++;

                // Save answer
                String insertAnswer = "INSERT INTO attempt_answers (attempt_id, question_id, selected_option, is_correct) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(insertAnswer)) {
                    stmt.setInt(1, attemptId);
                    stmt.setInt(2, q.id);
                    stmt.setString(3, selectedOption);
                    stmt.setBoolean(4, isCorrect);
                    stmt.executeUpdate();
                }
            }

            // Update attempt with score
            String updateAttempt = "UPDATE quiz_attempts SET completed_at = ?, score = ?, total = ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateAttempt)) {
                stmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
                stmt.setInt(2, correctCount);
                stmt.setInt(3, questions.size());
                stmt.setInt(4, attemptId);
                stmt.executeUpdate();
            }

            // Navigate to score screen
            showScoreScreen(correctCount, questions.size());

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Error submitting quiz: " + e.getMessage());
            messageLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void showScoreScreen(int correct, int total) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tcet/quizera/ScoreView.fxml"));
            Scene scene = new Scene(loader.load());
            
            ScoreViewController controller = loader.getController();
            controller.setScoreData(correct, total, userId, attemptId);
            
            Stage stage = (Stage) questionTextLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Quizera - Results");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Inner class to hold question data
    private static class Question {
        int id;
        String questionText;
        String optionA;
        String optionB;
        String optionC;
        String optionD;
        String correctOption;
        String difficulty;
    }
}
