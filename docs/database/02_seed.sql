-- =============================================================================
-- BASELINE PRODUCTION TESTING DATA SEED
-- Description: Dummy data adapted to new Java Models
-- =============================================================================

USE online_exam_db;

-- 1. USERS (Password is 'secure_password123' hashed with BCrypt)
-- Note: Replace these hashes with your actual Spring Security generated hashes if needed.
INSERT INTO users (email, password, full_name, role, roll_number, must_change_password, created_at, updated_at) VALUES 
('admin@cdac.in', '$2a$10$rZbc9.zZg7KqfH6W1iVkeOpvGj.w.C6L7L1/uVjAepKfeW7f0jM8a', 'Super Admin', 'ADMIN', 'EMP001', FALSE, NOW(), NOW()),
('pankaj@student.cdac.in', '$2a$10$rZbc9.zZg7KqfH6W1iVkeOpvGj.w.C6L7L1/uVjAepKfeW7f0jM8a', 'Pankaj Student', 'STUDENT', 'STU1001', FALSE, NOW(), NOW()),
('ayush@student.cdac.in', '$2a$10$rZbc9.zZg7KqfH6W1iVkeOpvGj.w.C6L7L1/uVjAepKfeW7f0jM8a', 'Ayush Student', 'STUDENT', 'STU1002', FALSE, NOW(), NOW());

-- 2. QUESTION BANK
-- MCQ Question
INSERT INTO question_bank (question_text, type, subject, topic, difficulty, option_a, option_b, option_c, option_d, correct_option, marks, created_by, created_at, updated_at) VALUES 
('Which of the following is not a feature of Java?', 'MCQ', 'Java Core', 'Fundamentals', 'EASY', 'Object-oriented', 'Use of pointers', 'Portable', 'Dynamic and Extensible', 'option_b', 2, 1, NOW(), NOW());

-- CODING Question
INSERT INTO question_bank (question_text, type, subject, topic, difficulty, starter_code, language, marks, created_by, created_at, updated_at) VALUES 
('Write a method that adds two integers and returns the sum.', 'CODING', 'Java Core', 'Methods', 'EASY', 'public int sum(int a, int b) {\n    // write your code here\n}', 'JAVA', 5, 1, NOW(), NOW());

-- 3. TEST CASES FOR BANK
INSERT INTO question_bank_test_cases (question_bank_id, input, expected_output, order_index) VALUES 
(2, '2, 3', '5', 1),
(2, '-1, 5', '4', 2);

-- 4. EXAM TEMPLATES
INSERT INTO exam_templates (name, description, status, version, duration_minutes, passing_percentage, created_by, created_at, updated_at) VALUES 
('CDAC Java Entrance Model', 'Standardized entrance validation test', 'ACTIVE', 1, 60, 40, 1, NOW(), NOW());

INSERT INTO template_questions (template_id, question_bank_id, marks, order_index) VALUES 
(1, 1, 2, 1),
(1, 2, 5, 2);

-- 5. LIVE EXAM INSTANCE
INSERT INTO exams (title, description, duration_minutes, passing_percentage, is_published, max_attempts, created_by, created_at, updated_at) VALUES 
('Java Core Weekly Test - Week 1', 'Evaluate basic Java knowledge including loops and basic OOPs.', 30, 40.0, TRUE, 1, 1, NOW(), NOW());

-- 6. EXAM INSTANCE QUESTIONS (Copied from Bank for this specific exam)
INSERT INTO questions (exam_id, question_text, type, option_a, option_b, option_c, option_d, correct_option, starter_code, language, marks, order_index, created_at) VALUES 
(1, 'Which of the following is not a feature of Java?', 'MCQ', 'Object-oriented', 'Use of pointers', 'Portable', 'Dynamic and Extensible', 'option_b', NULL, NULL, 2, 1, NOW()),
(1, 'Write a method that adds two integers and returns the sum.', 'CODING', NULL, NULL, NULL, NULL, NULL, 'public int sum(int a, int b) {\n    // write your code here\n}', 'JAVA', 5, 2, NOW());

-- 7. EXAM INSTANCE TEST CASES
INSERT INTO test_cases (question_id, input, expected_output, order_index) VALUES 
(2, '2, 3', '5', 1),
(2, '-1, 5', '4', 2);

-- 8. ASSIGN STUDENTS TO LIVE EXAM
INSERT INTO exam_assigned_students (exam_id, student_id, assigned_at) VALUES 
(1, 2, NOW()),
(1, 3, NOW());