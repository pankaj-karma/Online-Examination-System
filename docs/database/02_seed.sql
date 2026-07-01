-- =============================================================================
-- MASTER SEED DATA (02_seed.sql)
-- All passwords default to: 'secure_password123' (BCrypt Hashed)
-- =============================================================================

USE online_exam_db;

-- 1. SEED SAAS HIERARCHY ACCOUNTS
INSERT INTO users (id, email, password, full_name, role, verification_status, organization_name, roll_number, must_change_password, created_at, updated_at) VALUES 
(1, 'superadmin@cdac.in', '$2a$10$rZbc9.zZg7KqfH6W1iVkeOpvGj.w.C6L7L1/uVjAepKfeW7f0jM8a', 'Platform SuperAdmin', 'SUPER_ADMIN', 'APPROVED', 'CDAC Portal HQ', 'EMP000', FALSE, NOW(), NOW()),
(2, 'dps_admin@cdac.in', '$2a$10$rZbc9.zZg7KqfH6W1iVkeOpvGj.w.C6L7L1/uVjAepKfeW7f0jM8a', 'DPS Principal Admin', 'ORG_ADMIN', 'APPROVED', 'Delhi Public School', 'EMP101', FALSE, NOW(), NOW()),
(3, 'pending_org@cdac.in', '$2a$10$rZbc9.zZg7KqfH6W1iVkeOpvGj.w.C6L7L1/uVjAepKfeW7f0jM8a', 'Unverified Institute', 'ORG_ADMIN', 'PENDING', 'Apex Institute of Tech', 'EMP102', FALSE, NOW(), NOW()),
(4, 'examiner@cdac.in', '$2a$10$rZbc9.zZg7KqfH6W1iVkeOpvGj.w.C6L7L1/uVjAepKfeW7f0jM8a', 'John Examiner', 'EXAMINER', 'APPROVED', 'Delhi Public School', 'FAC201', FALSE, NOW(), NOW()),
(5, 'pankaj@student.cdac.in', '$2a$10$rZbc9.zZg7KqfH6W1iVkeOpvGj.w.C6L7L1/uVjAepKfeW7f0jM8a', 'Pankaj Student', 'STUDENT', 'APPROVED', 'Delhi Public School', 'STU1001', FALSE, NOW(), NOW());

-- 2. SEED SAMPLE QUESTION BANK & TEMPLATES
INSERT INTO question_bank (id, question_text, type, subject, topic, difficulty, option_a, option_b, option_c, option_d, correct_option, marks, created_by, created_at, updated_at) VALUES 
(1, 'Which concept guarantees encapsulation in Java?', 'MCQ', 'Core Java', 'OOPs', 'EASY', 'Polymorphism', 'Access Modifiers', 'Inheritance', 'Compilation', 'option_b', 2, 2, NOW(), NOW());

INSERT INTO exam_templates (id, name, description, status, version, duration_minutes, passing_percentage, created_by, created_at, updated_at) VALUES 
(1, 'DPS Term 1 Screening', 'Standardized evaluation template', 'ACTIVE', 1, 45, 40, 2, NOW(), NOW());

INSERT INTO template_questions (template_id, question_bank_id, marks, order_index) VALUES (1, 1, 2, 1);

-- 3. SEED ACTIVE EXAM SESSION
INSERT INTO exams (id, title, description, duration_minutes, passing_percentage, is_published, created_by, created_at, updated_at) VALUES 
(1, 'Java Fundamentals Mid-Term', 'Live assessment window', 30, 40.0, TRUE, 4, NOW(), NOW());

INSERT INTO questions (exam_id, question_text, type, option_a, option_b, option_c, option_d, correct_option, marks, order_index, created_at) VALUES 
(1, 'Which concept guarantees encapsulation in Java?', 'MCQ', 'Polymorphism', 'Access Modifiers', 'Inheritance', 'Compilation', 'option_b', 2, 1, NOW());

INSERT INTO exam_assigned_students (exam_id, student_id, assigned_at) VALUES (1, 5, NOW());