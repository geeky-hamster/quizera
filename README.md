# Quizera - Interactive Quiz Application

<div align="center">

![Java](https://img.shields.io/badge/Java-11-orange?style=flat&logo=java)
![JavaFX](https://img.shields.io/badge/JavaFX-25.0.1-blue?style=flat&logo=java)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=flat&logo=mysql)
![Maven](https://img.shields.io/badge/Maven-3.8.0-red?style=flat&logo=apachemaven)
![License](https://img.shields.io/badge/License-MIT-green?style=flat)

**A comprehensive quiz management system built with JavaFX and MySQL**

[Features](#features) • [Architecture](#architecture) • [Installation](#installation) • [Usage](#usage) • [Database Schema](#database-schema)

</div>

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Project Structure](#project-structure)
- [Modules & Controllers](#modules--controllers)
- [Application Flow](#application-flow)
- [Database Schema](#database-schema)
- [Installation Guide](#installation-guide)
- [Configuration](#configuration)
- [Usage Guide](#usage-guide)
- [Screenshots](#screenshots)
- [Future Enhancements](#future-enhancements)
- [Contributing](#contributing)
- [License](#license)

---

## 🎯 Overview

**Quizera** is a full-featured quiz application that provides an interactive platform for users to test their knowledge across various programming topics. The application supports multiple difficulty levels (Easy, Medium, Hard) and provides comprehensive result tracking and analytics.

The system implements a **role-based access control** mechanism with two distinct user types:
- **Users**: Can take quizzes, view results, and track their progress
- **Admins**: Can manage categories, questions, users, and view system statistics

---

## ✨ Features

### For Users
- 🔐 **Secure Authentication**: User registration and login system
- 📚 **Multiple Categories**: Java, Python, JavaScript, and more
- 🎚️ **Three Difficulty Levels**: Easy, Medium, and Hard quizzes
- ⏱️ **Timed Quizzes**: 10-minute timer for each quiz attempt
- 📊 **Real-time Scoring**: Immediate feedback on quiz performance
- 📈 **Progress Tracking**: View all past attempts with detailed analytics
- 🔍 **Result Filtering**: Filter results by category and difficulty
- 💯 **Performance Metrics**: Average scores, high scores, and total attempts
- 📝 **Detailed Review**: Review individual questions and answers

### For Administrators
- 👥 **User Management**: View, edit, and manage user accounts
- 📂 **Category Management**: Add, edit, and delete quiz categories
- ❓ **Question Bank**: Comprehensive question management system
- 📊 **System Statistics**: Dashboard with user engagement metrics
- 🔒 **Role-based Access**: Secure admin panel with authentication
- 🎯 **Quiz Configuration**: Set difficulty levels and category associations

### Technical Features
- 🎨 **Modern UI**: Clean and intuitive JavaFX interface
- 🔄 **Real-time Updates**: Dynamic content loading and refresh
- 💾 **Persistent Storage**: MySQL database integration
- 🛡️ **Input Validation**: Comprehensive form validation
- 🔐 **Secure Password**: Password-based authentication
- 📱 **Responsive Design**: Adaptable UI components

---

## 🛠️ Technology Stack

| Category | Technology | Version | Purpose |
|----------|-----------|---------|---------|
| **Language** | Java | 11 | Core programming language |
| **UI Framework** | JavaFX | 25.0.1 | Desktop application GUI |
| **Database** | MySQL | 8.0+ | Data persistence |
| **Build Tool** | Maven | 3.8.0 | Dependency management & build |
| **JDBC Driver** | MySQL Connector/J | 8.0.33 | Database connectivity |
| **Architecture** | MVC | - | Model-View-Controller pattern |

---

## 🏗️ System Architecture

Quizera follows the **Model-View-Controller (MVC)** architectural pattern:

```
┌─────────────────────────────────────────────────────────────┐
│                        QUIZERA SYSTEM                        │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌──────────────┐      ┌──────────────┐      ┌──────────┐  │
│  │              │      │              │      │          │  │
│  │    VIEW      │◄────►│  CONTROLLER  │◄────►│  MODEL   │  │
│  │   (FXML)     │      │   (Java)     │      │  (Java)  │  │
│  │              │      │              │      │          │  │
│  └──────────────┘      └──────────────┘      └──────────┘  │
│         ▲                      ▲                    ▲        │
│         │                      │                    │        │
│         └──────────────────────┼────────────────────┘        │
│                                │                             │
│                                ▼                             │
│                       ┌────────────────┐                     │
│                       │   MySQL DB     │                     │
│                       │   (quiz_db)    │                     │
│                       └────────────────┘                     │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

### Component Breakdown

#### 1. **View Layer (FXML Files)**
- Defines the user interface using JavaFX FXML
- Located in `src/main/resources/com/tcet/quizera/`
- Provides visual representation of application screens
- Handles user interactions through event bindings

#### 2. **Controller Layer (Java Classes)**
- Implements business logic and event handling
- Located in `src/main/java/com/tcet/quizera/controller/`
- Mediates between View and Model
- Manages navigation and data flow

#### 3. **Model Layer (Java Classes)**
- Represents data structures and database entities
- Located in `src/main/java/com/tcet/quizera/modal/`
- Handles database connections and operations
- Provides data abstraction

---

## 📁 Project Structure

```
quizera/
│
├── pom.xml                          # Maven configuration file
├── quiz_db_setup.sql               # Database initialization script
├── nbactions.xml                   # NetBeans IDE configuration
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── module-info.java              # Java module descriptor
│   │   │   └── com/tcet/quizera/
│   │   │       ├── Launcher.java             # Application launcher
│   │   │       │
│   │   │       ├── main/
│   │   │       │   └── MainApp.java          # JavaFX Application entry point
│   │   │       │
│   │   │       ├── modal/                    # Data Models
│   │   │       │   ├── DBConnection.java     # Database connection manager
│   │   │       │   └── User.java             # User entity model
│   │   │       │
│   │   │       ├── controller/               # MVC Controllers
│   │   │       │   ├── LoginController.java              # Login logic
│   │   │       │   ├── RegisterController.java           # Registration logic
│   │   │       │   ├── AdminDashboardController.java     # Admin main dashboard
│   │   │       │   ├── AdminStatsController.java         # Admin statistics
│   │   │       │   ├── ManageCategoriesController.java   # Category CRUD
│   │   │       │   ├── ManageQuestionsController.java    # Question CRUD
│   │   │       │   ├── ManageUsersController.java        # User management
│   │   │       │   ├── UserDashboardController.java      # User dashboard
│   │   │       │   ├── CategoryViewController.java       # Category details
│   │   │       │   ├── QuizViewController.java           # Quiz taking interface
│   │   │       │   ├── ScoreViewController.java          # Score display
│   │   │       │   ├── ViewResultsController.java        # Results history
│   │   │       │   └── AttemptDetailsController.java     # Detailed attempt view
│   │   │       │
│   │   │       ├── util/                     # Utility Classes
│   │   │       │   └── UIHelper.java         # UI helper utilities
│   │   │       │
│   │   │       └── test/                     # Testing
│   │   │           └── DatabaseTest.java     # Database connection test
│   │   │
│   │   └── resources/
│   │       └── com/tcet/quizera/            # FXML View Files
│   │           ├── Login.fxml
│   │           ├── Register.fxml
│   │           ├── AdminDashboard.fxml
│   │           ├── AdminStats.fxml
│   │           ├── ManageCategories.fxml
│   │           ├── ManageQuestions.fxml
│   │           ├── ManageUsers.fxml
│   │           ├── UserDashboard.fxml
│   │           ├── CategoryView.fxml
│   │           ├── QuizView.fxml
│   │           ├── ScoreView.fxml
│   │           ├── ViewResults.fxml
│   │           └── AttemptDetails.fxml
│   │
│   └── target/                      # Compiled output (generated)
│
└── README.md                        # This file
```

---

## 🎮 Modules & Controllers

### 1. Authentication Module

#### **LoginController.java**
**Purpose**: Handles user authentication and role-based routing

**Key Features**:
- Username/email-based login
- Password verification
- Role detection (admin/user)
- Session management
- Error handling with user feedback

**Flow**:
```
User Input → Validation → Database Query → Role Check → Route to Dashboard
```

**Methods**:
- `handleLogin()`: Validates credentials and redirects based on role
- `navigateToRegister()`: Switches to registration screen

---

#### **RegisterController.java**
**Purpose**: Manages new user registration

**Key Features**:
- User input validation
- Duplicate username/email detection
- Password security
- Default role assignment ('user')
- Auto-redirect to login after successful registration

**Flow**:
```
User Input → Validation → Duplicate Check → Insert User → Navigate to Login
```

**Methods**:
- `handleRegister()`: Creates new user account
- `navigateToLogin()`: Returns to login screen

---

### 2. User Module

#### **UserDashboardController.java**
**Purpose**: Main dashboard for regular users

**Key Features**:
- Category grid display
- Quiz count per category
- Visual category cards with hover effects
- User welcome message
- Navigation to quiz categories
- Access to results history

**UI Components**:
- Dynamic category cards (3 columns layout)
- Quiz count indicators
- Search functionality (prepared)
- Logout button

**Methods**:
- `loadCategories()`: Fetches and displays all quiz categories
- `createCategoryCard()`: Creates visual card for each category
- `getQuizCount()`: Calculates available quizzes per category
- `openCategory()`: Navigates to category detail view
- `handleViewResults()`: Opens results history
- `handleLogout()`: Returns to login

---

#### **CategoryViewController.java**
**Purpose**: Displays available quizzes within a selected category

**Key Features**:
- Lists quizzes by difficulty level
- Shows question count per quiz
- Start quiz button for each difficulty
- Breadcrumb navigation
- Minimum 10 questions required per quiz

**Flow**:
```
Category Selected → Load Available Difficulties → Display Quiz Cards → Start Quiz
```

**Methods**:
- `setCategoryData()`: Initializes view with category information
- `loadQuizzes()`: Queries available quiz difficulties
- `createQuizCard()`: Creates quiz selection card
- `startQuiz()`: Launches quiz interface
- `goBack()`: Returns to user dashboard

---

#### **QuizViewController.java**
**Purpose**: Core quiz-taking interface with timer and question navigation

**Key Features**:
- 10 random questions per quiz
- 10-minute countdown timer
- Question navigation (previous/next)
- Answer selection with radio buttons
- Answer persistence during navigation
- Auto-submit on timer expiration
- Confirmation dialog before submission

**Quiz Properties**:
- **Duration**: 600 seconds (10 minutes)
- **Questions**: 10 per attempt
- **Selection**: Random from category/difficulty
- **Navigation**: Bidirectional with answer preservation

**Inner Classes**:
- `Question`: Data structure for question details

**Methods**:
- `setQuizData()`: Initializes quiz with parameters
- `loadQuestions()`: Fetches random questions from database
- `createAttempt()`: Records quiz attempt start
- `startTimer()`: Initiates countdown timer
- `displayQuestion()`: Shows current question with options
- `saveCurrentAnswer()`: Stores user's answer
- `handlePrevious()`: Navigate to previous question
- `handleNext()`: Navigate to next question
- `handleSubmit()`: Submit quiz with confirmation
- `submitQuiz()`: Calculate score and save results
- `showScoreScreen()`: Navigate to results view

**Timer Behavior**:
- Updates every second
- Red warning when < 60 seconds remaining
- Auto-submit when timer reaches zero
- Stops on manual submission

---

#### **ScoreViewController.java**
**Purpose**: Displays quiz results with performance analysis

**Key Features**:
- Score display (correct/total)
- Percentage calculation
- Correct/wrong answer breakdown
- Performance-based messages
- Color-coded feedback (green/blue/orange)

**Performance Tiers**:
- 🎉 **Excellent** (≥80%): Green message
- 👍 **Good** (60-79%): Blue message
- 💪 **Keep Trying** (<60%): Orange message

**Methods**:
- `setScoreData()`: Calculates and displays results
- `loadUsername()`: Retrieves user information
- `backToDashboard()`: Returns to main dashboard
- `viewDetails()`: Future feature for detailed review

---

#### **ViewResultsController.java**
**Purpose**: Historical view of all quiz attempts

**Key Features**:
- Complete attempt history
- Summary statistics (total, average, high score)
- Filter by category and difficulty
- Sort by completion date (newest first)
- Performance indicators (color-coded scores)
- Detailed view access

**Statistics Displayed**:
- Total attempts
- Average score percentage
- Highest score achieved

**Methods**:
- `setUserId()`: Initializes view for specific user
- `loadStatistics()`: Calculates summary metrics
- `loadResults()`: Fetches attempt history
- `createResultCard()`: Creates visual card for each attempt
- `viewAttemptDetails()`: Opens detailed attempt view
- `handleFilter()`: Applies category/difficulty filters
- `handleClearFilter()`: Resets all filters

---

#### **AttemptDetailsController.java**
**Purpose**: Shows question-by-question review of a quiz attempt

**Key Features**:
- Complete question list with user answers
- Correct answer indication
- Right/wrong answer highlighting
- Score summary
- Question difficulty display

---

### 3. Admin Module

#### **AdminDashboardController.java**
**Purpose**: Central navigation hub for administrators

**Key Features**:
- Access to all management modules
- Statistics overview
- Category management
- Question bank management
- User account management
- Logout functionality

**Navigation Options**:
- View Statistics
- Manage Categories
- Manage Questions
- Manage Users

**Methods**:
- `showStatistics()`: Opens admin statistics view
- `showCategories()`: Opens category management
- `showQuestions()`: Opens question management
- `showUsers()`: Opens user management
- `handleLogout()`: Returns to login

---

#### **AdminStatsController.java**
**Purpose**: Comprehensive system analytics for administrators

**Key Features**:
- Total user count
- Total quiz attempts
- Average score metrics
- Category-wise statistics
- User engagement data
- Performance trends

---

#### **ManageCategoriesController.java**
**Purpose**: CRUD operations for quiz categories

**Key Features**:
- Add new categories
- View all categories
- Edit category names
- Delete categories (with confirmation)
- Category usage statistics
- Input validation

**Database Operations**:
- INSERT: Create new category
- SELECT: List all categories
- UPDATE: Modify category details
- DELETE: Remove category (cascades to questions)

**Methods**:
- `loadCategories()`: Displays all categories
- `handleAddCategory()`: Creates new category
- `handleDeleteCategory()`: Removes category with confirmation
- `handleBack()`: Returns to admin dashboard

---

#### **ManageQuestionsController.java**
**Purpose**: Complete question bank management system

**Key Features**:
- Add new questions with multiple options
- Select correct answer
- Assign category and difficulty
- View all questions with filters
- Delete questions
- Visual question cards
- Filter by category/difficulty
- Correct answer indicator (✓)

**Question Properties**:
- Category assignment
- Difficulty level (EASY/MEDIUM/HARD)
- Question text
- Four options (A, B, C, D)
- Correct answer designation

**Methods**:
- `initialize()`: Sets up combo boxes
- `loadCategories()`: Populates category dropdown
- `loadQuestions()`: Displays question list with filters
- `handleAddQuestion()`: Inserts new question
- `handleDeleteQuestion()`: Removes question with confirmation
- `handleFilter()`: Applies search filters
- `handleClearFilter()`: Resets all filters
- `createQuestionCard()`: Creates visual card for display

**Form Validation**:
- All fields required
- Category selection mandatory
- Difficulty selection required
- Correct answer must be specified

---

#### **ManageUsersController.java**
**Purpose**: User account administration

**Key Features**:
- View all registered users
- User role management
- Account deletion
- User statistics (quiz attempts, scores)
- Registration date display
- Email verification

---

### 4. Data Models

#### **DBConnection.java**
**Purpose**: Centralized database connection management

**Configuration**:
```java
URL: jdbc:mysql://localhost:3306/quiz_db
USER: root
PASSWORD: root
```

**Methods**:
- `connect()`: Returns MySQL database connection

**Usage Pattern**:
```java
try (Connection conn = DBConnection.connect()) {
    // Database operations
}
```

---

#### **User.java**
**Purpose**: User entity representation

**Properties**:
- `id`: Unique identifier
- `username`: Login username
- `email`: User email address
- `password`: User password (plain text - consider encryption)
- `role`: User role (admin/user)
- `created_at`: Registration timestamp

**Constructors**:
- Full constructor (all fields)
- Registration constructor (username, password, email)

---

### 5. Utility Classes

#### **UIHelper.java**
**Purpose**: Common UI operations and helpers

**Features**:
- Dialog creation
- Alert management
- Common UI operations
- Style helpers

---

## 🔄 Application Flow

### User Journey Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                        APPLICATION FLOW                          │
└─────────────────────────────────────────────────────────────────┘

                          START
                            │
                            ▼
                    ┌───────────────┐
                    │  Login Screen │
                    └───────┬───────┘
                            │
                ┌───────────┴───────────┐
                │                       │
                ▼                       ▼
        ┌──────────────┐        ┌──────────────┐
        │  New User?   │        │ Existing User│
        │  Register    │        │   Login      │
        └──────┬───────┘        └──────┬───────┘
               │                       │
               └───────────┬───────────┘
                           │
                    ┌──────▼──────┐
                    │ Role Check  │
                    └──────┬──────┘
                           │
              ┌────────────┴────────────┐
              │                         │
              ▼                         ▼
    ┌─────────────────┐       ┌─────────────────┐
    │  Admin Dashboard│       │  User Dashboard │
    └────────┬────────┘       └────────┬────────┘
             │                          │
    ┌────────┴────────┐                │
    │                 │                ▼
    ▼                 ▼        ┌───────────────┐
┌───────┐      ┌──────────┐   │Select Category│
│Stats  │      │ Manage   │   └───────┬───────┘
└───────┘      │Categories│           │
               │Questions │           ▼
               │Users     │   ┌───────────────┐
               └──────────┘   │Choose Difficulty│
                              └───────┬───────┘
                                      │
                                      ▼
                              ┌───────────────┐
                              │  Take Quiz    │
                              │  (10 mins)    │
                              └───────┬───────┘
                                      │
                                      ▼
                              ┌───────────────┐
                              │  View Score   │
                              └───────┬───────┘
                                      │
                          ┌───────────┴───────────┐
                          │                       │
                          ▼                       ▼
                  ┌───────────────┐       ┌──────────────┐
                  │ Back to Home  │       │ View Details │
                  └───────────────┘       └──────────────┘
```

### Quiz Taking Flow (Detailed)

```
Quiz Start
    │
    ├──> Load 10 Random Questions
    │
    ├──> Create Attempt Record (DB)
    │
    ├──> Start 10-minute Timer
    │
    ├──> Display Question 1
    │
    │    ┌─────────────────┐
    └───►│ Question Screen │
         └────────┬────────┘
                  │
        ┌─────────┼─────────┐
        │         │         │
        ▼         ▼         ▼
    Previous   Answer   Next
    Question  Selection Question
        │         │         │
        └────────►└────────►│
                            │
                  ┌─────────┴─────────┐
                  │                   │
                  ▼                   ▼
         All Answered?          Timer Expired?
                  │                   │
                  ├──NO──►Continue    │
                  │                   │
                  └──YES──►┐          │
                           │◄─────────┘
                           │
                           ▼
                    Confirm Submit
                           │
                           ▼
                   Calculate Score
                           │
                           ├──> Save Answers (DB)
                           │
                           ├──> Update Attempt (DB)
                           │
                           ▼
                    Display Results
```

### Database Operations Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    DATABASE OPERATIONS                       │
└─────────────────────────────────────────────────────────────┘

User Registration:
    INSERT INTO users (username, email, password, role)
         ↓
    Check for duplicates
         ↓
    Return success/failure

User Login:
    SELECT * FROM users WHERE (username = ? OR email = ?) AND password = ?
         ↓
    Verify credentials
         ↓
    Return user object + role

Load Categories:
    SELECT * FROM categories ORDER BY name
         ↓
    Return category list

Load Questions (Quiz):
    SELECT * FROM questions 
    WHERE category_id = ? AND difficulty = ? 
    ORDER BY RAND() LIMIT 10
         ↓
    Return 10 random questions

Create Quiz Attempt:
    INSERT INTO quiz_attempts (user_id, category_id, difficulty, started_at)
         ↓
    Return attempt_id

Submit Quiz:
    FOR each answer:
        INSERT INTO attempt_answers (attempt_id, question_id, selected_option, is_correct)
         ↓
    UPDATE quiz_attempts SET completed_at = ?, score = ?, total = ?
         ↓
    Return final score

View Results:
    SELECT qa.*, c.name FROM quiz_attempts qa
    JOIN categories c ON qa.category_id = c.id
    WHERE qa.user_id = ? AND qa.score IS NOT NULL
    ORDER BY qa.completed_at DESC
         ↓
    Return attempts list
```

---

## 🗄️ Database Schema

### Entity-Relationship Diagram

```
┌────────────────┐
│     USERS      │
├────────────────┤
│ id (PK)        │──────┐
│ username       │      │
│ email          │      │ 1
│ password       │      │
│ role           │      │
│ created_at     │      │
└────────────────┘      │
                        │
                        │ *
                        │
                        ├──────────────┐
                        │              │
                        ▼              │
            ┌────────────────────┐    │
            │  QUIZ_ATTEMPTS     │    │
            ├────────────────────┤    │
            │ id (PK)            │    │
            │ user_id (FK)       │────┘
            │ category_id (FK)   │────┐
            │ difficulty         │    │
            │ started_at         │    │
            │ completed_at       │    │
            │ score              │    │
            │ total              │    │
            └─────────┬──────────┘    │
                      │                │
                      │ 1              │
                      │                │
                      │ *              │
                      │                │
            ┌─────────▼──────────┐    │
            │ ATTEMPT_ANSWERS    │    │
            ├────────────────────┤    │
            │ id (PK)            │    │
            │ attempt_id (FK)    │    │
            │ question_id (FK)   │────┤
            │ selected_option    │    │
            │ is_correct         │    │
            │ created_at         │    │
            └────────────────────┘    │
                                      │ 1
                                      │
                                      │
                                      │ *
                                      │
            ┌────────────────────┐    │
            │    QUESTIONS       │    │
            ├────────────────────┤    │
            │ id (PK)            │◄───┤
            │ category_id (FK)   │────┤
            │ question_text      │    │
            │ option_a           │    │
            │ option_b           │    │
            │ option_c           │    │
            │ option_d           │    │
            │ correct_option     │    │
            │ difficulty         │    │
            │ created_at         │    │
            └────────────────────┘    │
                                      │
                                      │ 1
                                      │
                                      │ *
                                      │
            ┌────────────────────┐    │
            │   CATEGORIES       │    │
            ├────────────────────┤    │
            │ id (PK)            │◄───┘
            │ name               │
            │ created_at         │
            └────────────────────┘
```

### Table Definitions

#### 1. **users**
Stores user account information

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | Unique user identifier |
| username | VARCHAR(50) | NOT NULL, UNIQUE | Login username |
| email | VARCHAR(100) | NOT NULL, UNIQUE | User email address |
| password | VARCHAR(255) | NOT NULL | User password |
| role | VARCHAR(20) | NOT NULL, DEFAULT 'user' | User role (admin/user) |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Registration date |

**Indexes**: username, email, role

---

#### 2. **categories**
Stores quiz categories

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | Unique category identifier |
| name | VARCHAR(100) | NOT NULL, UNIQUE | Category name |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation date |

**Indexes**: name

---

#### 3. **questions**
Stores quiz questions with multiple choice options

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | Unique question identifier |
| category_id | INT | NOT NULL, FOREIGN KEY → categories(id) | Associated category |
| question_text | TEXT | NOT NULL | The question |
| option_a | VARCHAR(255) | NOT NULL | Option A |
| option_b | VARCHAR(255) | NOT NULL | Option B |
| option_c | VARCHAR(255) | NOT NULL | Option C |
| option_d | VARCHAR(255) | NOT NULL | Option D |
| correct_option | CHAR(1) | NOT NULL | Correct answer (A/B/C/D) |
| difficulty | VARCHAR(20) | NOT NULL | EASY/MEDIUM/HARD |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation date |

**Indexes**: category_id, difficulty, (category_id, difficulty)

**Cascade**: ON DELETE CASCADE (deletes questions when category is deleted)

---

#### 4. **quiz_attempts**
Records user quiz attempts and scores

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | Unique attempt identifier |
| user_id | INT | NOT NULL, FOREIGN KEY → users(id) | User who took quiz |
| category_id | INT | NOT NULL, FOREIGN KEY → categories(id) | Quiz category |
| difficulty | VARCHAR(20) | NOT NULL | Quiz difficulty level |
| started_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Start time |
| completed_at | TIMESTAMP | NULL | Completion time |
| score | INT | NULL | Number of correct answers |
| total | INT | NULL | Total questions (usually 10) |

**Indexes**: user_id, category_id, completed_at, (user_id, completed_at)

**Cascade**: ON DELETE CASCADE

---

#### 5. **attempt_answers**
Stores individual answers for each quiz attempt

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | Unique answer identifier |
| attempt_id | INT | NOT NULL, FOREIGN KEY → quiz_attempts(id) | Associated attempt |
| question_id | INT | NOT NULL, FOREIGN KEY → questions(id) | Question answered |
| selected_option | CHAR(1) | NOT NULL | User's answer (A/B/C/D) |
| is_correct | BOOLEAN | NOT NULL | Whether answer was correct |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Answer timestamp |

**Indexes**: attempt_id, question_id

**Cascade**: ON DELETE CASCADE

---

### Sample Data

The database includes pre-populated sample data:

**Users**:
- Admin account: `admin@quizapp.com` / `admin123`
- Test user: `sknsk1125@gmail.com` / `ssk@2009`

**Categories**:
- Java
- Python
- JavaScript

**Questions**: 90 total questions
- 10 EASY questions per category (3 × 10 = 30)
- 10 MEDIUM questions per category (3 × 10 = 30)
- 10 HARD questions per category (3 × 10 = 30)

---

## 🚀 Installation Guide

### Prerequisites

Ensure you have the following installed on your system:

1. **Java Development Kit (JDK) 11 or higher**
   ```bash
   java -version
   ```

2. **Apache Maven 3.8.0 or higher**
   ```bash
   mvn -version
   ```

3. **MySQL Server 8.0 or higher**
   ```bash
   mysql --version
   ```

4. **Git** (optional, for cloning)
   ```bash
   git --version
   ```

---

### Installation Steps

#### Step 1: Clone or Download the Project

**Option A: Clone with Git**
```bash
git clone https://github.com/geeky-hamster/quizera.git
cd quizera
```

**Option B: Download ZIP**
- Download the project ZIP file
- Extract to a directory of your choice
- Navigate to the extracted folder

---

#### Step 2: Set Up MySQL Database

1. **Start MySQL Server**
   ```bash
   # Windows
   net start MySQL80

   # Linux/Mac
   sudo service mysql start
   ```

2. **Login to MySQL**
   ```bash
   mysql -u root -p
   ```

3. **Run Database Setup Script**
   ```sql
   SOURCE d:/quizera/quiz_db_setup.sql;
   ```

   Or manually create database:
   ```bash
   mysql -u root -p < quiz_db_setup.sql
   ```

4. **Verify Database Creation**
   ```sql
   USE quiz_db;
   SHOW TABLES;
   SELECT COUNT(*) FROM questions;  -- Should return 90
   ```

---

#### Step 3: Configure Database Connection

Edit `src/main/java/com/tcet/quizera/modal/DBConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/quiz_db";
private static final String USER = "your_mysql_username";
private static final String PASSWORD = "your_mysql_password";
```

**Default Configuration**:
- URL: `jdbc:mysql://localhost:3306/quiz_db`
- Username: `root`
- Password: `root`

---

#### Step 4: Build the Project

```bash
# Clean and compile
mvn clean compile

# Package the application
mvn clean package
```

This will:
- Download all dependencies
- Compile Java source files
- Package the application as JAR

---

#### Step 5: Run the Application

**Option A: Using Maven**
```bash
mvn javafx:run
```

**Option B: Using Launcher Class**
```bash
mvn exec:java -Dexec.mainClass="com.tcet.quizera.Launcher"
```

**Option C: Run from IDE**
- Open project in NetBeans/IntelliJ/Eclipse
- Set `com.tcet.quizera.Launcher` as main class
- Click Run

---

### Troubleshooting

#### Common Issues

1. **Database Connection Error**
   ```
   Error: Communications link failure
   ```
   **Solution**: 
   - Verify MySQL is running
   - Check username/password in DBConnection.java
   - Ensure port 3306 is accessible

2. **JavaFX Module Error**
   ```
   Error: JavaFX runtime components are missing
   ```
   **Solution**: 
   - Ensure JDK 11+ is installed
   - Use `mvn javafx:run` instead of `mvn exec:java`

3. **Maven Build Failure**
   ```
   Error: Failed to execute goal
   ```
   **Solution**: 
   - Run `mvn clean install -U`
   - Delete `.m2/repository` and rebuild
   - Check internet connection for dependency download

4. **FXML Load Error**
   ```
   Error: Location is not set
   ```
   **Solution**: 
   - Verify FXML files are in `src/main/resources/com/tcet/quizera/`
   - Check file paths in controller `@FXML` annotations

---

## ⚙️ Configuration

### Database Configuration

File: `src/main/java/com/tcet/quizera/modal/DBConnection.java`

```java
public class DBConnection {
    // Customize these values for your environment
    private static final String URL = "jdbc:mysql://localhost:3306/quiz_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root";
    
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
```

### Maven Configuration

File: `pom.xml`

Key configurations:
- **Java Version**: 11 (source & target)
- **JavaFX Version**: 25.0.1
- **MySQL Connector**: 8.0.33

To change Java version:
```xml
<maven.compiler.source>17</maven.compiler.source>
<maven.compiler.target>17</maven.compiler.target>
```

---

## 📖 Usage Guide

### For Regular Users

#### 1. **Registration**
- Launch the application
- Click "Register" on login screen
- Enter username, email, and password
- Submit registration
- Automatically redirected to login

#### 2. **Taking a Quiz**
1. Login with your credentials
2. Browse available categories on dashboard
3. Click on a category card
4. Select difficulty level (Easy/Medium/Hard)
5. Click "Start Quiz"
6. Answer 10 questions within 10 minutes
7. Navigate using Previous/Next buttons
8. Click "Submit" when finished
9. View your score and performance

#### 3. **Viewing Results**
1. From user dashboard, click "My Results"
2. View summary statistics:
   - Total attempts
   - Average score
   - Highest score
3. Filter by category or difficulty
4. Click "View Details" on any attempt for question-by-question review

### For Administrators

#### 1. **Access Admin Panel**
- Login with admin credentials
- Admin email: `admin@quizapp.com`
- Admin password: `admin123`

#### 2. **Managing Categories**
1. Click "Manage Categories"
2. Add new category using form
3. View existing categories
4. Delete categories (removes associated questions)

#### 3. **Managing Questions**
1. Click "Manage Questions"
2. Fill in question details:
   - Select category
   - Choose difficulty
   - Enter question text
   - Provide four options
   - Mark correct answer
3. Click "Add Question"
4. Filter and view existing questions
5. Delete questions as needed

#### 4. **Managing Users**
1. Click "Manage Users"
2. View all registered users
3. See user statistics
4. Modify user roles
5. Delete user accounts

#### 5. **Viewing Statistics**
1. Click "View Statistics"
2. Review system metrics:
   - Total users
   - Total attempts
   - Average scores
   - Category performance

---

## 📸 Screenshots

### Login Screen
- Clean and modern interface
- Username/email login
- Registration link

### User Dashboard
- Category grid layout
- Visual category cards
- Quiz count indicators

### Quiz Interface
- Question display with timer
- Four multiple-choice options
- Navigation buttons
- Progress indicator

### Score Screen
- Performance summary
- Percentage display
- Motivational messages

### Admin Dashboard
- Management module access
- Statistics overview
- Navigation buttons

### Manage Questions
- Question entry form
- Existing questions list
- Filter options

---

## 🔮 Future Enhancements

### Planned Features

1. **Enhanced Security**
   - Password encryption (BCrypt/SHA-256)
   - Session management
   - CAPTCHA on registration
   - Two-factor authentication

2. **Advanced Quiz Features**
   - Multiple quiz types (True/False, Fill-in-blank)
   - Quiz scheduling
   - Randomized option order
   - Question pool management
   - Time per question option

3. **Reporting & Analytics**
   - Detailed performance graphs
   - Category-wise progress tracking
   - Comparative analysis
   - Export results to PDF/Excel
   - Performance trends over time

4. **Social Features**
   - Leaderboards
   - Achievement badges
   - Quiz sharing
   - Challenge friends
   - Discussion forums

5. **User Experience**
   - Dark mode theme
   - Customizable UI
   - Keyboard shortcuts
   - Sound effects
   - Animations

6. **Technical Improvements**
   - RESTful API backend
   - Microservices architecture
   - Cloud deployment
   - Mobile app version
   - Offline quiz capability

7. **Content Management**
   - Bulk question import (CSV/JSON)
   - Question versioning
   - Media support (images in questions)
   - LaTeX support for mathematical notation
   - Multi-language support

8. **Administrative Tools**
   - Advanced user analytics
   - System health monitoring
   - Backup/restore functionality
   - Audit logging
   - Role-based permissions

---

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

### How to Contribute

1. **Fork the Repository**
   ```bash
   git clone https://github.com/geeky-hamster/quizera.git
   ```

2. **Create a Feature Branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Make Your Changes**
   - Follow existing code style
   - Add comments for complex logic
   - Update documentation

4. **Test Your Changes**
   - Ensure application runs without errors
   - Test all affected functionality
   - Check database operations

5. **Commit Your Changes**
   ```bash
   git add .
   git commit -m "Add: brief description of changes"
   ```

6. **Push to Your Fork**
   ```bash
   git push origin feature/your-feature-name
   ```

7. **Create Pull Request**
   - Go to original repository
   - Click "New Pull Request"
   - Describe your changes
   - Submit for review

### Code Style Guidelines

- **Java**: Follow Oracle Java conventions
- **Indentation**: 4 spaces
- **Naming**: camelCase for variables/methods, PascalCase for classes
- **Comments**: Javadoc for public methods
- **Line Length**: Max 120 characters

---

## 📄 License

This project is licensed under the MIT License.

```
MIT License

Copyright (c) 2024 Quizera Team

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 👥 Authors

- **Geeky Hamster** - *Initial work* - [geeky-hamster](https://github.com/geeky-hamster)

---

## 🙏 Acknowledgments

- JavaFX community for excellent documentation
- MySQL for reliable database system
- Apache Maven for dependency management
- All contributors and testers

---

## 📞 Support

For issues, questions, or suggestions:

- **GitHub Issues**: [Create an issue](https://github.com/geeky-hamster/quizera/issues)
- **Email**: support@quizera.com
- **Documentation**: Check this README

---

## 📊 Project Status

🟢 **Active Development**

Current Version: 1.0-SNAPSHOT

Last Updated: November 2025

---

## 🔗 Related Resources

- [JavaFX Documentation](https://openjfx.io/)
- [MySQL Documentation](https://dev.mysql.com/doc/)
- [Maven Guide](https://maven.apache.org/guides/)
- [JDBC Tutorial](https://docs.oracle.com/javase/tutorial/jdbc/)

---

<div align="center">

**Made with ❤️ by the Quizera Team**

⭐ Star this repository if you find it helpful!

</div>
