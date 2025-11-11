package com.tcet.quizera.controller;

import com.tcet.quizera.modal.DBConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;

public class AdminDashboardController {

    @FXML private Label totalUsersLabel;
    @FXML private Label totalQuestionsLabel;
    @FXML private Label totalAttemptsLabel;
    @FXML private Label avgScoreLabel;
    @FXML private BarChart<String, Number> categoryQuestionsChart;
    @FXML private PieChart difficultyChart;
    @FXML private BarChart<String, Number> attemptsByCategoryChart;
    @FXML private PieChart userRolesChart;
    @FXML private TableView<QuizAttempt> recentAttemptsTable;
    @FXML private TableColumn<QuizAttempt, String> userColumn;
    @FXML private TableColumn<QuizAttempt, String> categoryColumn;
    @FXML private TableColumn<QuizAttempt, String> difficultyColumn;
    @FXML private TableColumn<QuizAttempt, String> scoreColumn;
    @FXML private TableColumn<QuizAttempt, String> dateColumn;
    @FXML private Button logoutButton;

    @FXML
    public void initialize() {
        setupTableColumns();
        loadAllStats();
    }

    private void setupTableColumns() {
        userColumn.setCellValueFactory(data -> data.getValue().usernameProperty());
        categoryColumn.setCellValueFactory(data -> data.getValue().categoryProperty());
        difficultyColumn.setCellValueFactory(data -> data.getValue().difficultyProperty());
        scoreColumn.setCellValueFactory(data -> data.getValue().scoreProperty());
        dateColumn.setCellValueFactory(data -> data.getValue().dateProperty());
    }

    private void loadAllStats() {
        loadSummaryStats();
        loadCategoryQuestionsChart();
        loadDifficultyChart();
        loadAttemptsByCategoryChart();
        loadUserRolesChart();
        loadRecentAttempts();
    }

    private void loadSummaryStats() {
        try (Connection conn = DBConnection.connect()) {
            // Total Users
            String usersQuery = "SELECT COUNT(*) as count FROM users";
            try (PreparedStatement stmt = conn.prepareStatement(usersQuery);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    totalUsersLabel.setText(String.valueOf(rs.getInt("count")));
                }
            }

            // Total Questions
            String questionsQuery = "SELECT COUNT(*) as count FROM questions";
            try (PreparedStatement stmt = conn.prepareStatement(questionsQuery);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    totalQuestionsLabel.setText(String.valueOf(rs.getInt("count")));
                }
            }

            // Total Attempts & Avg Score
            String attemptsQuery = "SELECT COUNT(*) as count, AVG(score) as avg_score FROM quiz_attempts WHERE score IS NOT NULL";
            try (PreparedStatement stmt = conn.prepareStatement(attemptsQuery);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    totalAttemptsLabel.setText(String.valueOf(rs.getInt("count")));
                    avgScoreLabel.setText(String.format("%.0f%%", rs.getDouble("avg_score")));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadCategoryQuestionsChart() {
        String query = "SELECT c.name, COUNT(q.id) as count FROM categories c " +
                      "LEFT JOIN questions q ON c.id = q.category_id " +
                      "GROUP BY c.name ORDER BY c.name";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Questions");

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("name"), rs.getInt("count")));
            }

            categoryQuestionsChart.getData().add(series);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadDifficultyChart() {
        String query = "SELECT difficulty, COUNT(*) as count FROM questions GROUP BY difficulty";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

            while (rs.next()) {
                String difficulty = rs.getString("difficulty");
                int count = rs.getInt("count");
                pieData.add(new PieChart.Data(difficulty + " (" + count + ")", count));
            }

            difficultyChart.setData(pieData);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadAttemptsByCategoryChart() {
        String query = "SELECT c.name, COUNT(qa.id) as count FROM categories c " +
                      "LEFT JOIN quiz_attempts qa ON c.id = qa.category_id " +
                      "GROUP BY c.name ORDER BY c.name";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Attempts");

            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("name"), rs.getInt("count")));
            }

            attemptsByCategoryChart.getData().add(series);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadUserRolesChart() {
        String query = "SELECT role, COUNT(*) as count FROM users GROUP BY role";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

            while (rs.next()) {
                String role = rs.getString("role");
                int count = rs.getInt("count");
                pieData.add(new PieChart.Data(role.toUpperCase() + " (" + count + ")", count));
            }

            userRolesChart.setData(pieData);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRecentAttempts() {
        String query = "SELECT u.username, c.name as category, qa.difficulty, qa.score, qa.total, qa.completed_at " +
                      "FROM quiz_attempts qa " +
                      "JOIN users u ON qa.user_id = u.id " +
                      "JOIN categories c ON qa.category_id = c.id " +
                      "WHERE qa.score IS NOT NULL " +
                      "ORDER BY qa.completed_at DESC LIMIT 10";

        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            ObservableList<QuizAttempt> attempts = FXCollections.observableArrayList();
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

            while (rs.next()) {
                String username = rs.getString("username");
                String category = rs.getString("category");
                String difficulty = rs.getString("difficulty");
                int score = rs.getInt("score");
                int total = rs.getInt("total");
                String date = dateFormat.format(rs.getTimestamp("completed_at"));

                attempts.add(new QuizAttempt(username, category, difficulty, 
                                             score + "/" + total + " (" + (score * 100 / total) + "%)", 
                                             date));
            }

            recentAttemptsTable.setItems(attempts);

        } catch (Exception e) {
            e.printStackTrace();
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

    // Inner class for TableView
    public static class QuizAttempt {
        private final SimpleStringProperty username;
        private final SimpleStringProperty category;
        private final SimpleStringProperty difficulty;
        private final SimpleStringProperty score;
        private final SimpleStringProperty date;

        public QuizAttempt(String username, String category, String difficulty, String score, String date) {
            this.username = new SimpleStringProperty(username);
            this.category = new SimpleStringProperty(category);
            this.difficulty = new SimpleStringProperty(difficulty);
            this.score = new SimpleStringProperty(score);
            this.date = new SimpleStringProperty(date);
        }

        public SimpleStringProperty usernameProperty() { return username; }
        public SimpleStringProperty categoryProperty() { return category; }
        public SimpleStringProperty difficultyProperty() { return difficulty; }
        public SimpleStringProperty scoreProperty() { return score; }
        public SimpleStringProperty dateProperty() { return date; }
    }
}
