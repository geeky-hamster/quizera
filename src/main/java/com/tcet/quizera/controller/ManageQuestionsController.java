package com.tcet.quizera.controller;

import com.tcet.quizera.modal.DBConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

public class ManageQuestionsController {

    @FXML private ComboBox<String> categoryCombo;
    @FXML private ComboBox<String> difficultyCombo;
    @FXML private TextArea questionTextArea;
    @FXML private TextField optionAField;
    @FXML private TextField optionBField;
    @FXML private TextField optionCField;
    @FXML private TextField optionDField;
    @FXML private ComboBox<String> correctAnswerCombo;
    @FXML private Label messageLabel;
    @FXML private Button backButton;
    @FXML private VBox questionsContainer;
    @FXML private ComboBox<String> filterCategoryCombo;
    @FXML private ComboBox<String> filterDifficultyCombo;

    private Map<String, Integer> categoryMap = new HashMap<>();

    @FXML
    public void initialize() {
        // Initialize combo boxes
        difficultyCombo.getItems().addAll("EASY", "MEDIUM", "HARD");
        correctAnswerCombo.getItems().addAll("A", "B", "C", "D");
        filterDifficultyCombo.getItems().addAll("EASY", "MEDIUM", "HARD");

        loadCategories();
        loadQuestions();
    }

    private void loadCategories() {
        String query = "SELECT id, name FROM categories ORDER BY name";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            categoryCombo.getItems().clear();
            filterCategoryCombo.getItems().clear();
            categoryMap.clear();

            while (rs.next()) {
                String name = rs.getString("name");
                int id = rs.getInt("id");
                categoryMap.put(name, id);
                categoryCombo.getItems().add(name);
                filterCategoryCombo.getItems().add(name);
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading categories: " + e.getMessage(), "red");
        }
    }

    private void loadQuestions() {
        String query = "SELECT q.id, c.name as category, q.difficulty, q.question_text, " +
                      "q.option_a, q.option_b, q.option_c, q.option_d, q.correct_option " +
                      "FROM questions q JOIN categories c ON q.category_id = c.id ";

        String categoryFilter = filterCategoryCombo.getValue();
        String difficultyFilter = filterDifficultyCombo.getValue();

        if (categoryFilter != null || difficultyFilter != null) {
            query += "WHERE ";
            if (categoryFilter != null) {
                query += "c.name = ? ";
                if (difficultyFilter != null) {
                    query += "AND q.difficulty = ? ";
                }
            } else if (difficultyFilter != null) {
                query += "q.difficulty = ? ";
            }
        }

        query += "ORDER BY c.name, q.difficulty, q.id";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            int paramIndex = 1;
            if (categoryFilter != null) {
                stmt.setString(paramIndex++, categoryFilter);
            }
            if (difficultyFilter != null) {
                stmt.setString(paramIndex, difficultyFilter);
            }

            ResultSet rs = stmt.executeQuery();

            questionsContainer.getChildren().clear();

            while (rs.next()) {
                int id = rs.getInt("id");
                String category = rs.getString("category");
                String difficulty = rs.getString("difficulty");
                String questionText = rs.getString("question_text");
                String optionA = rs.getString("option_a");
                String optionB = rs.getString("option_b");
                String optionC = rs.getString("option_c");
                String optionD = rs.getString("option_d");
                String correctOption = rs.getString("correct_option");

                VBox questionCard = createQuestionCard(id, category, difficulty, questionText,
                        optionA, optionB, optionC, optionD, correctOption);
                questionsContainer.getChildren().add(questionCard);
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error loading questions: " + e.getMessage(), "red");
        }
    }

    private VBox createQuestionCard(int id, String category, String difficulty, String questionText,
                                    String optionA, String optionB, String optionC, String optionD,
                                    String correctOption) {
        VBox card = new VBox(8);
        card.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-padding: 15; " +
                     "-fx-background-color: white; -fx-background-radius: 5;");

        Label headerLabel = new Label(String.format("ID: %d | %s | %s", id, category, difficulty));
        headerLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label questionLabel = new Label("Q: " + questionText);
        questionLabel.setWrapText(true);
        questionLabel.setStyle("-fx-font-size: 14px;");

        VBox optionsBox = new VBox(3);
        optionsBox.getChildren().addAll(
                new Label("A) " + optionA + (correctOption.equals("A") ? " ✓" : "")),
                new Label("B) " + optionB + (correctOption.equals("B") ? " ✓" : "")),
                new Label("C) " + optionC + (correctOption.equals("C") ? " ✓" : "")),
                new Label("D) " + optionD + (correctOption.equals("D") ? " ✓" : ""))
        );

        Button deleteButton = new Button("Delete");
        deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> handleDeleteQuestion(id));

        card.getChildren().addAll(headerLabel, questionLabel, optionsBox, deleteButton);
        return card;
    }

    @FXML
    private void handleAddQuestion() {
        String category = categoryCombo.getValue();
        String difficulty = difficultyCombo.getValue();
        String questionText = questionTextArea.getText().trim();
        String optionA = optionAField.getText().trim();
        String optionB = optionBField.getText().trim();
        String optionC = optionCField.getText().trim();
        String optionD = optionDField.getText().trim();
        String correctAnswer = correctAnswerCombo.getValue();

        if (category == null || difficulty == null || questionText.isEmpty() ||
            optionA.isEmpty() || optionB.isEmpty() || optionC.isEmpty() ||
            optionD.isEmpty() || correctAnswer == null) {
            showMessage("Please fill all fields!", "red");
            return;
        }

        int categoryId = categoryMap.get(category);

        String query = "INSERT INTO questions (category_id, question_text, option_a, option_b, " +
                      "option_c, option_d, correct_option, difficulty) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, categoryId);
            stmt.setString(2, questionText);
            stmt.setString(3, optionA);
            stmt.setString(4, optionB);
            stmt.setString(5, optionC);
            stmt.setString(6, optionD);
            stmt.setString(7, correctAnswer);
            stmt.setString(8, difficulty);

            stmt.executeUpdate();

            showMessage("Question added successfully!", "green");
            handleClear();
            loadQuestions();

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Error adding question: " + e.getMessage(), "red");
        }
    }

    @FXML
    private void handleClear() {
        categoryCombo.setValue(null);
        difficultyCombo.setValue(null);
        questionTextArea.clear();
        optionAField.clear();
        optionBField.clear();
        optionCField.clear();
        optionDField.clear();
        correctAnswerCombo.setValue(null);
    }

    @FXML
    private void handleFilter() {
        loadQuestions();
    }

    @FXML
    private void handleClearFilter() {
        filterCategoryCombo.setValue(null);
        filterDifficultyCombo.setValue(null);
        loadQuestions();
    }

    private void handleDeleteQuestion(int id) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Question");
        alert.setHeaderText("Are you sure you want to delete this question?");
        alert.setContentText("This action cannot be undone.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            String query = "DELETE FROM questions WHERE id = ?";

            try (Connection conn = DBConnection.connect();
                 PreparedStatement stmt = conn.prepareStatement(query)) {

                stmt.setInt(1, id);
                stmt.executeUpdate();

                showMessage("Question deleted successfully!", "green");
                loadQuestions();

            } catch (Exception e) {
                e.printStackTrace();
                showMessage("Error deleting question: " + e.getMessage(), "red");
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
