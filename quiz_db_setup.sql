-- ========================================
-- Quizera Database Setup Script
-- Complete database schema with sample data
-- ========================================

-- Drop database if exists (use with caution)
-- DROP DATABASE IF EXISTS quiz_db;

-- Create database
CREATE DATABASE IF NOT EXISTS quiz_db;
USE quiz_db;

-- ========================================
-- TABLE 1: users
-- Stores user account information
-- ========================================
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'user',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- TABLE 2: categories
-- Stores quiz categories
-- ========================================
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- TABLE 3: questions
-- Stores quiz questions with options
-- ========================================
CREATE TABLE IF NOT EXISTS questions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    question_text TEXT NOT NULL,
    option_a VARCHAR(255) NOT NULL,
    option_b VARCHAR(255) NOT NULL,
    option_c VARCHAR(255) NOT NULL,
    option_d VARCHAR(255) NOT NULL,
    correct_option CHAR(1) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    INDEX idx_category (category_id),
    INDEX idx_difficulty (difficulty),
    INDEX idx_category_difficulty (category_id, difficulty)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- TABLE 4: quiz_attempts
-- Stores user quiz attempts and scores
-- ========================================
CREATE TABLE IF NOT EXISTS quiz_attempts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category_id INT NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    score INT NULL,
    total INT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE,
    INDEX idx_user (user_id),
    INDEX idx_category (category_id),
    INDEX idx_completed (completed_at),
    INDEX idx_user_completed (user_id, completed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- TABLE 5: attempt_answers
-- Stores individual answers for each attempt
-- ========================================
CREATE TABLE IF NOT EXISTS attempt_answers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    attempt_id INT NOT NULL,
    question_id INT NOT NULL,
    selected_option CHAR(1) NOT NULL,
    is_correct BOOLEAN NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (attempt_id) REFERENCES quiz_attempts(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    INDEX idx_attempt (attempt_id),
    INDEX idx_question (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- SAMPLE DATA
-- ========================================

-- Insert test users
INSERT INTO users (username, email, password, role) VALUES 
('admin', 'admin@quizapp.com', 'admin123', 'admin'),
('testuser', 'sknsk1125@gmail.com', 'ssk@2009', 'user')
ON DUPLICATE KEY UPDATE username = username;

-- Insert categories
INSERT INTO categories (name) VALUES 
('Java'),
('Python'),
('JavaScript')
ON DUPLICATE KEY UPDATE name = name;

-- ========================================
-- QUESTIONS: Java - Easy (10 questions)
-- ========================================
INSERT INTO questions (category_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
((SELECT id FROM categories WHERE name = 'Java'), 'What is the size of int in Java?', '2 bytes', '4 bytes', '8 bytes', '16 bytes', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which keyword is used to create a class in Java?', 'class', 'Class', 'struct', 'type', 'A', 'EASY'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the extension of Java source files?', '.java', '.class', '.jar', '.exe', 'A', 'EASY'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which method is the entry point of a Java program?', 'start()', 'main()', 'run()', 'execute()', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the default value of boolean in Java?', 'true', 'false', '0', 'null', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which package is imported by default in Java?', 'java.util', 'java.lang', 'java.io', 'java.net', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is used to compile Java programs?', 'javac', 'java', 'jvm', 'jre', 'A', 'EASY'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which symbol is used for single-line comments in Java?', '//', '/*', '#', '--', 'A', 'EASY'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the parent class of all classes in Java?', 'System', 'Object', 'Class', 'Main', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which data type is used to store decimal numbers?', 'int', 'float', 'boolean', 'char', 'B', 'EASY')
ON DUPLICATE KEY UPDATE question_text = question_text;

-- ========================================
-- QUESTIONS: Java - Medium (10 questions)
-- ========================================
INSERT INTO questions (category_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
((SELECT id FROM categories WHERE name = 'Java'), 'What is method overloading?', 'Same method name with different parameters', 'Different method names with same parameters', 'Using static methods', 'Using final methods', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which keyword is used to prevent inheritance?', 'final', 'static', 'abstract', 'private', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the purpose of the finally block?', 'Handle exceptions', 'Execute code after try-catch', 'Define constants', 'Create threads', 'B', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which interface is implemented by ArrayList?', 'Map', 'List', 'Set', 'Queue', 'B', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the difference between == and equals()?', '== compares references, equals() compares content', 'No difference', '== compares content, equals() compares references', 'Both compare references', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which collection allows duplicate elements?', 'Set', 'Map', 'List', 'TreeSet', 'C', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is encapsulation in Java?', 'Hiding implementation details', 'Multiple inheritance', 'Method overloading', 'Exception handling', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which keyword is used to create an interface?', 'class', 'interface', 'abstract', 'implements', 'B', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the purpose of the super keyword?', 'Call parent class constructor', 'Create new object', 'Define static method', 'Handle exceptions', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which exception is thrown when array index is out of bounds?', 'NullPointerException', 'ArrayIndexOutOfBoundsException', 'IOException', 'ArithmeticException', 'B', 'MEDIUM')
ON DUPLICATE KEY UPDATE question_text = question_text;

-- ========================================
-- QUESTIONS: Java - Hard (10 questions)
-- ========================================
INSERT INTO questions (category_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
((SELECT id FROM categories WHERE name = 'Java'), 'What is the time complexity of HashMap get operation?', 'O(1)', 'O(n)', 'O(log n)', 'O(n log n)', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which design pattern is used in java.io classes?', 'Singleton', 'Factory', 'Decorator', 'Observer', 'C', 'HARD'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is volatile keyword used for?', 'Thread visibility', 'Prevent inheritance', 'Constant values', 'Garbage collection', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the difference between Callable and Runnable?', 'Callable returns value and throws exception', 'No difference', 'Runnable returns value', 'Callable cannot throw exception', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which garbage collector is used by default in Java 11?', 'Serial GC', 'Parallel GC', 'G1 GC', 'ZGC', 'C', 'HARD'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the purpose of WeakReference?', 'Allow garbage collection of referenced objects', 'Prevent garbage collection', 'Increase performance', 'Thread synchronization', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the diamond problem in Java?', 'Multiple inheritance conflict', 'Syntax error', 'Runtime exception', 'Memory leak', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Java'), 'Which concurrent collection is lock-free?', 'Hashtable', 'Collections.synchronizedList', 'ConcurrentHashMap', 'Vector', 'C', 'HARD'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the purpose of CompletableFuture?', 'Asynchronous programming', 'File handling', 'Database connection', 'GUI development', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Java'), 'What is the difference between Stream and ParallelStream?', 'ParallelStream uses multiple threads', 'No difference', 'Stream is faster', 'ParallelStream is sequential', 'A', 'HARD')
ON DUPLICATE KEY UPDATE question_text = question_text;

-- ========================================
-- QUESTIONS: Python - Easy (10 questions)
-- ========================================
INSERT INTO questions (category_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
((SELECT id FROM categories WHERE name = 'Python'), 'What is the extension of Python files?', '.py', '.python', '.p', '.pt', 'A', 'EASY'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which keyword is used to define a function in Python?', 'function', 'def', 'func', 'define', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is the output of print(type([]))?', 'list', 'array', 'tuple', 'dict', 'A', 'EASY'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which symbol is used for comments in Python?', '//', '#', '/*', '--', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is used to create a dictionary in Python?', '[]', '()', '{}', '<>', 'C', 'EASY'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which function is used to get user input in Python?', 'input()', 'scan()', 'read()', 'get()', 'A', 'EASY'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is the keyword to import modules in Python?', 'include', 'import', 'require', 'use', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which data type is immutable in Python?', 'list', 'dict', 'set', 'tuple', 'D', 'EASY'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is the output of print(2 ** 3)?', '6', '8', '9', '23', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which keyword is used for loops in Python?', 'loop', 'for', 'repeat', 'while', 'B', 'EASY')
ON DUPLICATE KEY UPDATE question_text = question_text;

-- ========================================
-- QUESTIONS: Python - Medium (10 questions)
-- ========================================
INSERT INTO questions (category_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
((SELECT id FROM categories WHERE name = 'Python'), 'What is a lambda function?', 'Anonymous function', 'Named function', 'Class method', 'Static function', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which decorator is used to create a static method?', '@static', '@staticmethod', '@class', '@classmethod', 'B', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is list comprehension?', 'Compact way to create lists', 'List comparison', 'List sorting', 'List concatenation', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Python'), 'What does *args allow in function parameters?', 'Variable number of arguments', 'Pointer arguments', 'Array arguments', 'String arguments', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which method is used to add an element to a list?', 'add()', 'append()', 'insert()', 'push()', 'B', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is the purpose of __init__ method?', 'Constructor', 'Destructor', 'String representation', 'Comparison', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which keyword is used for exception handling?', 'catch', 'except', 'error', 'handle', 'B', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is the difference between is and ==?', 'is checks identity, == checks equality', 'No difference', 'is checks equality, == checks identity', 'Both check identity', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which module is used for regular expressions?', 're', 'regex', 'regexp', 'reg', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is a generator in Python?', 'Function that yields values', 'Class that generates objects', 'Module generator', 'Variable generator', 'A', 'MEDIUM')
ON DUPLICATE KEY UPDATE question_text = question_text;

-- ========================================
-- QUESTIONS: Python - Hard (10 questions)
-- ========================================
INSERT INTO questions (category_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
((SELECT id FROM categories WHERE name = 'Python'), 'What is the GIL in Python?', 'Global Interpreter Lock', 'General Interface Library', 'Graphical Interface Layer', 'Generic Input Library', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which method is used for deep copying?', 'copy()', 'deepcopy()', 'clone()', 'duplicate()', 'B', 'HARD'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is a metaclass in Python?', 'Class of a class', 'Abstract class', 'Interface', 'Module', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is the purpose of __slots__?', 'Restrict attributes and save memory', 'Define class methods', 'Create interfaces', 'Handle exceptions', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which async keyword is used to define coroutines?', 'async', 'await', 'asyncio', 'coroutine', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is the difference between @staticmethod and @classmethod?', 'classmethod receives class as first argument', 'No difference', 'staticmethod receives class', 'classmethod cannot access class', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is monkey patching?', 'Runtime modification of classes/modules', 'Type of testing', 'Error handling', 'Performance optimization', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Python'), 'Which protocol makes an object iterable?', '__iter__ and __next__', '__getitem__', '__len__', '__str__', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is the purpose of contextvars?', 'Context-local state for async code', 'Variable declaration', 'Type checking', 'Memory management', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'Python'), 'What is the descriptor protocol?', '__get__, __set__, __delete__', '__init__, __del__', '__str__, __repr__', '__call__, __new__', 'A', 'HARD')
ON DUPLICATE KEY UPDATE question_text = question_text;

-- ========================================
-- QUESTIONS: JavaScript - Easy (10 questions)
-- ========================================
INSERT INTO questions (category_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
((SELECT id FROM categories WHERE name = 'JavaScript'), 'Which keyword is used to declare a variable in JavaScript?', 'var', 'variable', 'let', 'const', 'A', 'EASY'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the extension of JavaScript files?', '.javascript', '.js', '.java', '.jsx', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'Which function is used to print in console?', 'print()', 'console.log()', 'log()', 'write()', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What symbol is used for single-line comments?', '#', '//', '/*', '--', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'Which method is used to add an element to an array?', 'add()', 'append()', 'push()', 'insert()', 'C', 'EASY'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the correct way to create a function?', 'function myFunc()', 'def myFunc()', 'func myFunc()', 'create myFunc()', 'A', 'EASY'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'Which operator is used for strict equality?', '==', '===', '=', '!=', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the output of typeof null?', 'null', 'undefined', 'object', 'number', 'C', 'EASY'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'Which keyword is used to create a constant?', 'constant', 'const', 'final', 'static', 'B', 'EASY'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is used to access object properties?', 'Dot notation', 'Colon', 'Arrow', 'Asterisk', 'A', 'EASY')
ON DUPLICATE KEY UPDATE question_text = question_text;

-- ========================================
-- QUESTIONS: JavaScript - Medium (10 questions)
-- ========================================
INSERT INTO questions (category_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is a closure in JavaScript?', 'Function with access to outer scope', 'Closed object', 'Protected method', 'Private class', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the purpose of promises?', 'Handle asynchronous operations', 'Create objects', 'Define classes', 'Loop through arrays', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'Which method is used to iterate over an array?', 'for()', 'forEach()', 'loop()', 'iterate()', 'B', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the difference between let and var?', 'let has block scope, var has function scope', 'No difference', 'let is constant, var is variable', 'var is constant, let is variable', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is destructuring in JavaScript?', 'Extract values from arrays/objects', 'Delete properties', 'Destroy objects', 'Create structures', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'Which keyword is used for asynchronous functions?', 'await', 'async', 'promise', 'defer', 'B', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the spread operator?', '...', '***', '+++', '&&&', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is event bubbling?', 'Event propagates from child to parent', 'Event stops at element', 'Event moves to siblings', 'Event is cancelled', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'Which method converts JSON string to object?', 'JSON.parse()', 'JSON.stringify()', 'JSON.convert()', 'JSON.toObject()', 'A', 'MEDIUM'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is arrow function syntax?', '() => {}', '-> {}', '=> () {}', '<> {}', 'A', 'MEDIUM')
ON DUPLICATE KEY UPDATE question_text = question_text;

-- ========================================
-- QUESTIONS: JavaScript - Hard (10 questions)
-- ========================================
INSERT INTO questions (category_id, question_text, option_a, option_b, option_c, option_d, correct_option, difficulty) VALUES
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the event loop in JavaScript?', 'Mechanism for handling async operations', 'Type of loop', 'Event handler', 'DOM manipulation', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is prototypal inheritance?', 'Objects inherit from other objects', 'Classes inherit from classes', 'Functions inherit properties', 'No inheritance in JS', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is a WeakMap?', 'Map with weak key references', 'Map with weak values', 'Slower map implementation', 'Thread-safe map', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the purpose of Symbol?', 'Create unique identifiers', 'Mathematical operations', 'String operations', 'Type conversion', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is a Proxy in JavaScript?', 'Object that intercepts operations', 'Network proxy', 'Design pattern', 'Security feature', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the difference between call() and apply()?', 'apply() takes array of arguments', 'No difference', 'call() takes array', 'apply() cannot change context', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is currying?', 'Transform function with multiple args to sequence of functions', 'Function optimization', 'Error handling', 'Type checking', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the temporal dead zone?', 'Time before variable declaration', 'Memory leak area', 'Event queue', 'Garbage collection zone', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is a generator function?', 'Function that can pause and resume', 'Function that creates objects', 'Async function', 'Callback function', 'A', 'HARD'),
((SELECT id FROM categories WHERE name = 'JavaScript'), 'What is the purpose of Object.freeze()?', 'Make object immutable', 'Stop execution', 'Save object state', 'Serialize object', 'A', 'HARD')
ON DUPLICATE KEY UPDATE question_text = question_text;

-- ========================================
-- VERIFICATION QUERIES
-- Run these to verify the setup
-- ========================================

-- Check total counts
SELECT 'Users' as Table_Name, COUNT(*) as Count FROM users
UNION ALL
SELECT 'Categories', COUNT(*) FROM categories
UNION ALL
SELECT 'Questions', COUNT(*) FROM questions
UNION ALL
SELECT 'Quiz Attempts', COUNT(*) FROM quiz_attempts
UNION ALL
SELECT 'Attempt Answers', COUNT(*) FROM attempt_answers;

-- Check questions by category and difficulty
SELECT 
    c.name as Category,
    q.difficulty as Difficulty,
    COUNT(*) as Question_Count
FROM questions q
JOIN categories c ON q.category_id = c.id
GROUP BY c.name, q.difficulty
ORDER BY c.name, q.difficulty;

-- Display all users
SELECT username, email, role, created_at FROM users;

-- ========================================
-- SETUP COMPLETE
-- ========================================
-- You can now run the Quizera application
-- Default credentials:
--   Admin: admin@quizapp.com / admin123
--   User:  sknsk1125@gmail.com / ssk@2009
-- ========================================
