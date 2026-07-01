-- =============================================================================
-- MASTER SYSTEM SCHEMA (01_schema.sql)
-- Target: MySQL 8.0+ | Enterprise Multi-Tenant SaaS Edition
-- =============================================================================

CREATE DATABASE IF NOT EXISTS online_exam_db;
USE online_exam_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS cheating_flags;
DROP TABLE IF EXISTS answers;
DROP TABLE IF EXISTS attempts;
DROP TABLE IF EXISTS test_cases;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS exam_assigned_students;
DROP TABLE IF EXISTS exams;
DROP TABLE IF EXISTS template_questions;
DROP TABLE IF EXISTS exam_templates;
DROP TABLE IF EXISTS question_bank_test_cases;
DROP TABLE IF EXISTS question_bank_tags;
DROP TABLE IF EXISTS question_bank;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. USERS & SAAS TENANT IDENTITY
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL, -- SUPER_ADMIN, ORG_ADMIN, EXAMINER, STUDENT
    verification_status VARCHAR(50) NOT NULL DEFAULT 'APPROVED', -- PENDING, APPROVED, REJECTED, SUSPENDED
    organization_name VARCHAR(255),
    roll_number VARCHAR(100) UNIQUE,
    must_change_password BOOLEAN DEFAULT FALSE,
    created_at DATETIME,
    updated_at DATETIME
);

-- 2. CENTRAL QUESTION BANK
CREATE TABLE question_bank (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_text TEXT NOT NULL,
    type VARCHAR(50) NOT NULL, -- MCQ, CODING
    subject VARCHAR(255),
    topic VARCHAR(255),
    difficulty VARCHAR(50),
    option_a TEXT,
    option_b TEXT,
    option_c TEXT,
    option_d TEXT,
    correct_option VARCHAR(255),
    starter_code TEXT,
    expected_output TEXT,
    language VARCHAR(50),
    marks INT NOT NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE TABLE question_bank_tags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_bank_id BIGINT NOT NULL,
    tag VARCHAR(255) NOT NULL,
    FOREIGN KEY (question_bank_id) REFERENCES question_bank(id) ON DELETE CASCADE
);

CREATE TABLE question_bank_test_cases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_bank_id BIGINT NOT NULL,
    input TEXT,
    expected_output TEXT NOT NULL,
    order_index INT,
    FOREIGN KEY (question_bank_id) REFERENCES question_bank(id) ON DELETE CASCADE
);

-- 3. EXAM TEMPLATES
CREATE TABLE exam_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL,
    version INT NOT NULL,
    duration_minutes INT NOT NULL,
    passing_percentage INT NOT NULL,
    shuffle_questions BOOLEAN DEFAULT FALSE,
    max_attempts INT DEFAULT 1,
    show_answers_before_submit BOOLEAN DEFAULT FALSE,
    show_results_after_exam BOOLEAN DEFAULT FALSE,
    created_by BIGINT NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE TABLE template_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    template_id BIGINT NOT NULL,
    question_bank_id BIGINT NOT NULL,
    marks INT NOT NULL,
    order_index INT,
    FOREIGN KEY (template_id) REFERENCES exam_templates(id) ON DELETE CASCADE,
    FOREIGN KEY (question_bank_id) REFERENCES question_bank(id) ON DELETE RESTRICT
);

-- 4. LIVE EXAMS & INSTANCE QUESTIONS
CREATE TABLE exams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    duration_minutes INT NOT NULL,
    passing_percentage DOUBLE NOT NULL,
    is_published BOOLEAN DEFAULT FALSE,
    shuffle_questions BOOLEAN DEFAULT FALSE,
    max_attempts INT DEFAULT 1,
    extra_time_minutes INT DEFAULT 0,
    show_answers_before_submit BOOLEAN DEFAULT FALSE,
    show_results_after_exam BOOLEAN DEFAULT FALSE,
    start_time DATETIME,
    end_time DATETIME,
    created_by BIGINT NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE TABLE questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    type VARCHAR(50) NOT NULL,
    option_a TEXT,
    option_b TEXT,
    option_c TEXT,
    option_d TEXT,
    correct_option VARCHAR(255),
    starter_code TEXT,
    expected_output TEXT,
    language VARCHAR(50),
    marks INT NOT NULL,
    order_index INT,
    created_at DATETIME,
    FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE
);

CREATE TABLE test_cases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    input TEXT,
    expected_output TEXT NOT NULL,
    order_index INT,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

CREATE TABLE exam_assigned_students (
    exam_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    assigned_at DATETIME,
    PRIMARY KEY (exam_id, student_id),
    FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 5. ATTEMPTS, SUBMISSIONS & PROCTORING LOGS
CREATE TABLE attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    started_at DATETIME NOT NULL,
    submitted_at DATETIME,
    last_saved_at DATETIME,
    time_remaining_seconds INT NOT NULL,
    score DOUBLE,
    total_marks DOUBLE NOT NULL,
    percentage DOUBLE,
    passed BOOLEAN,
    tab_switch_count INT DEFAULT 0,
    fullscreen_exit_count INT DEFAULT 0,
    copy_paste_count INT DEFAULT 0,
    suspicious_score INT DEFAULT 0,
    created_at DATETIME,
    FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_option VARCHAR(255),
    code TEXT,
    is_correct BOOLEAN DEFAULT FALSE,
    marks_obtained INT DEFAULT 0,
    answered_at DATETIME,
    UNIQUE(attempt_id, question_id),
    FOREIGN KEY (attempt_id) REFERENCES attempts(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

CREATE TABLE cheating_flags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT NOT NULL,
    type VARCHAR(100) NOT NULL,
    timestamp DATETIME NOT NULL,
    details TEXT,
    FOREIGN KEY (attempt_id) REFERENCES attempts(id) ON DELETE CASCADE
);