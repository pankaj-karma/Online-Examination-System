-- ============================================================
-- TestNexus Online Examination Platform — Production Database Schema
-- Target: MySQL 8.0+
-- Generated from: frontend codebase analysis (v12)
-- ============================================================

CREATE DATABASE IF NOT EXISTS testnexus
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE testnexus;

-- ============================================================
-- 1. USERS
-- Covers: superadmin, faculty, student roles.
-- No public registration — only superadmin creates accounts.
-- ============================================================
CREATE TABLE users (
    id                  BIGINT          NOT NULL AUTO_INCREMENT,
    name                VARCHAR(150)    NOT NULL,
    email               VARCHAR(200)    NOT NULL,
    password            VARCHAR(255)    NOT NULL,          -- bcrypt hash
    role                ENUM('superadmin','faculty','student') NOT NULL,
    must_change_password TINYINT(1)     NOT NULL DEFAULT 1,
    can_edit_profile    TINYINT(1)      NOT NULL DEFAULT 0, -- superadmin can always edit; others need permission
    -- Faculty-specific
    dept                VARCHAR(100)    NULL,
    subject             VARCHAR(100)    NULL,
    -- Student-specific
    roll_no             VARCHAR(50)     NULL,
    branch              VARCHAR(100)    NULL,
    -- Audit
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uq_users_email (email),
    KEY idx_users_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 2. QUESTIONS (polymorphic: mcq | coding | sql | webdev)
-- ============================================================
CREATE TABLE questions (
    id                  VARCHAR(50)     NOT NULL,          -- e.g. '1', 'c1', 's1', 'w1' — kept as string to match frontend IDs; use UUID in production
    type                ENUM('mcq','coding','sql','webdev') NOT NULL,
    subj                VARCHAR(100)    NOT NULL,
    topic               VARCHAR(150)    NULL,
    difficulty          ENUM('Easy','Medium','Hard') NOT NULL DEFAULT 'Easy',
    marks               INT             NOT NULL DEFAULT 2,
    created_by          BIGINT          NULL,              -- FK → users.id (faculty)
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- MCQ fields
    question_text       TEXT            NULL,
    option_a            VARCHAR(500)    NULL,
    option_b            VARCHAR(500)    NULL,
    option_c            VARCHAR(500)    NULL,
    option_d            VARCHAR(500)    NULL,
    correct_option      TINYINT         NULL CHECK (correct_option BETWEEN 0 AND 3),

    -- Coding/SQL/WebDev shared
    title               VARCHAR(300)    NULL,
    description         TEXT            NULL,

    -- Coding-specific
    starter_html        MEDIUMTEXT      NULL,              -- also used by WebDev

    -- SQL-specific
    sample_answer       TEXT            NULL,
    expected_output     JSON            NULL,              -- array of row objects
    schema_definition   JSON            NULL,              -- { tableName: [{col, type}] }

    -- WebDev-specific
    criteria            JSON            NULL,              -- array of strings

    PRIMARY KEY (id),
    KEY idx_questions_type (type),
    KEY idx_questions_subj (subj),
    KEY idx_questions_created_by (created_by),
    CONSTRAINT fk_questions_user FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 3. QUESTION_TAGS  (Coding questions can have multiple tags)
-- ============================================================
CREATE TABLE question_tags (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    question_id VARCHAR(50) NOT NULL,
    tag         VARCHAR(100) NOT NULL,

    PRIMARY KEY (id),
    KEY idx_qtags_question (question_id),
    CONSTRAINT fk_qtags_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 4. QUESTION_EXAMPLES  (Coding: sample input/output pairs)
-- ============================================================
CREATE TABLE question_examples (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    question_id VARCHAR(50) NOT NULL,
    input_text  TEXT        NOT NULL,
    output_text TEXT        NOT NULL,
    sort_order  INT         NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    KEY idx_qex_question (question_id),
    CONSTRAINT fk_qex_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 5. QUESTION_CONSTRAINTS  (Coding: constraint strings)
-- ============================================================
CREATE TABLE question_constraints (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    question_id VARCHAR(50) NOT NULL,
    constraint_text VARCHAR(500) NOT NULL,
    sort_order  INT         NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    KEY idx_qcon_question (question_id),
    CONSTRAINT fk_qcon_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 6. QUESTION_TEST_CASES  (Coding: automated test cases)
-- ============================================================
CREATE TABLE question_test_cases (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    question_id     VARCHAR(50) NOT NULL,
    input_text      TEXT        NOT NULL,
    expected_output TEXT        NOT NULL,
    is_hidden       TINYINT(1)  NOT NULL DEFAULT 0,
    sort_order      INT         NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    KEY idx_qtc_question (question_id),
    CONSTRAINT fk_qtc_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 7. EXAMS
-- ============================================================
CREATE TABLE exams (
    id                  BIGINT          NOT NULL AUTO_INCREMENT,
    title               VARCHAR(300)    NOT NULL,
    mode                ENUM('mcq','coding','sql','webdev','both','all') NOT NULL DEFAULT 'mcq',
    duration_minutes    INT             NOT NULL DEFAULT 75,
    exam_date           DATE            NULL,
    start_time          TIME            NULL,
    end_time            TIME            NULL,
    instructions        TEXT            NULL,
    show_result         TINYINT(1)      NOT NULL DEFAULT 1,
    is_final_exam       TINYINT(1)      NOT NULL DEFAULT 0,
    webcam_enabled      TINYINT(1)      NOT NULL DEFAULT 1,
    randomize_questions TINYINT(1)      NOT NULL DEFAULT 0,
    randomize_options   TINYINT(1)      NOT NULL DEFAULT 0,
    status              ENUM('draft','pending_approval','active','rejected','closed') NOT NULL DEFAULT 'draft',
    created_by          BIGINT          NOT NULL,          -- FK → users.id (faculty)
    reviewed_by         BIGINT          NULL,              -- FK → users.id (superadmin or peer faculty)
    reject_reason       TEXT            NULL,
    approved_at         TIMESTAMP       NULL,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    KEY idx_exams_status (status),
    KEY idx_exams_created_by (created_by),
    KEY idx_exams_reviewed_by (reviewed_by),
    CONSTRAINT fk_exams_creator  FOREIGN KEY (created_by)  REFERENCES users(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_exams_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL  ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 8. EXAM_QUESTIONS  (junction: which questions belong to which exam)
-- ============================================================
CREATE TABLE exam_questions (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    exam_id     BIGINT      NOT NULL,
    question_id VARCHAR(50) NOT NULL,
    sort_order  INT         NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    UNIQUE KEY uq_eq_exam_question (exam_id, question_id),
    KEY idx_eq_question (question_id),
    CONSTRAINT fk_eq_exam     FOREIGN KEY (exam_id)     REFERENCES exams(id)     ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_eq_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 9. EXAM_ATTEMPTS  (one row per student per exam attempt)
-- ============================================================
CREATE TABLE exam_attempts (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    exam_id             BIGINT      NOT NULL,
    student_id          BIGINT      NOT NULL,
    student_name        VARCHAR(150) NOT NULL,             -- denormalised snapshot at attempt time
    submit_reason       ENUM('manual','time','tab_limit') NULL,
    tab_count           INT         NOT NULL DEFAULT 0,
    face_no_face_count  INT         NOT NULL DEFAULT 0,
    face_multi_count    INT         NOT NULL DEFAULT 0,
    time_used_seconds   INT         NOT NULL DEFAULT 0,
    -- Scores
    mcq_score           INT         NOT NULL DEFAULT 0,
    mcq_total           INT         NOT NULL DEFAULT 0,
    code_score          INT         NOT NULL DEFAULT 0,
    code_total          INT         NOT NULL DEFAULT 0,
    sql_score           INT         NOT NULL DEFAULT 0,
    sql_total           INT         NOT NULL DEFAULT 0,
    web_score           INT         NOT NULL DEFAULT 0,
    web_total           INT         NOT NULL DEFAULT 0,
    total_score         INT         NOT NULL DEFAULT 0,
    grand_total         INT         NOT NULL DEFAULT 0,
    percentage          DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    grade               VARCHAR(5)  NOT NULL DEFAULT 'F',
    pass                TINYINT(1)  NOT NULL DEFAULT 0,
    show_result         TINYINT(1)  NOT NULL DEFAULT 1,    -- snapshot of exam.show_result at submission
    is_final_exam       TINYINT(1)  NOT NULL DEFAULT 0,    -- snapshot
    certificate_issued  TINYINT(1)  NOT NULL DEFAULT 0,
    cert_id             VARCHAR(50) NULL,
    cert_issued_date    TIMESTAMP   NULL,
    submitted_at        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at          TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    KEY idx_ea_exam    (exam_id),
    KEY idx_ea_student (student_id),
    KEY idx_ea_cert    (cert_id),
    CONSTRAINT fk_ea_exam    FOREIGN KEY (exam_id)    REFERENCES exams(id) ON DELETE CASCADE  ON UPDATE CASCADE,
    CONSTRAINT fk_ea_student FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 10. ATTEMPT_MCQ_ANSWERS  (per-question answer for each attempt)
-- ============================================================
CREATE TABLE attempt_mcq_answers (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    attempt_id      BIGINT      NOT NULL,
    question_id     VARCHAR(50) NOT NULL,
    selected_option TINYINT     NULL,                      -- NULL = skipped; 0-3 = A-D
    is_correct      TINYINT(1)  NULL,
    marked_review   TINYINT(1)  NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    UNIQUE KEY uq_ama_attempt_question (attempt_id, question_id),
    KEY idx_ama_question (question_id),
    CONSTRAINT fk_ama_attempt  FOREIGN KEY (attempt_id)  REFERENCES exam_attempts(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_ama_question FOREIGN KEY (question_id) REFERENCES questions(id)     ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 11. ATTEMPT_CODE_SUBMISSIONS  (per-coding-problem per attempt)
-- ============================================================
CREATE TABLE attempt_code_submissions (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    attempt_id      BIGINT          NOT NULL,
    question_id     VARCHAR(50)     NOT NULL,
    language        ENUM('python','javascript','java','cpp') NOT NULL DEFAULT 'python',
    code_content    MEDIUMTEXT      NOT NULL,
    is_submitted    TINYINT(1)      NOT NULL DEFAULT 0,
    test_results    JSON            NULL,                  -- array of 'pass'|'fail'|null

    PRIMARY KEY (id),
    KEY idx_acs_attempt  (attempt_id),
    KEY idx_acs_question (question_id),
    CONSTRAINT fk_acs_attempt  FOREIGN KEY (attempt_id)  REFERENCES exam_attempts(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_acs_question FOREIGN KEY (question_id) REFERENCES questions(id)     ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 12. ATTEMPT_SQL_SUBMISSIONS  (per-SQL-problem per attempt)
-- ============================================================
CREATE TABLE attempt_sql_submissions (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    attempt_id      BIGINT      NOT NULL,
    question_id     VARCHAR(50) NOT NULL,
    sql_content     MEDIUMTEXT  NOT NULL,
    is_submitted    TINYINT(1)  NOT NULL DEFAULT 0,
    run_result      JSON        NULL,                      -- { rows: [], error: null }

    PRIMARY KEY (id),
    KEY idx_ass_attempt  (attempt_id),
    KEY idx_ass_question (question_id),
    CONSTRAINT fk_ass_attempt  FOREIGN KEY (attempt_id)  REFERENCES exam_attempts(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_ass_question FOREIGN KEY (question_id) REFERENCES questions(id)     ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 13. ATTEMPT_WEB_SUBMISSIONS  (per-webdev-problem per attempt)
-- ============================================================
CREATE TABLE attempt_web_submissions (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    attempt_id      BIGINT      NOT NULL,
    question_id     VARCHAR(50) NOT NULL,
    html_content    MEDIUMTEXT  NULL,
    css_content     MEDIUMTEXT  NULL,
    js_content      MEDIUMTEXT  NULL,
    is_submitted    TINYINT(1)  NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    KEY idx_aws_attempt  (attempt_id),
    KEY idx_aws_question (question_id),
    CONSTRAINT fk_aws_attempt  FOREIGN KEY (attempt_id)  REFERENCES exam_attempts(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_aws_question FOREIGN KEY (question_id) REFERENCES questions(id)     ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 14. EXAM_FEEDBACK  (post-exam student feedback)
-- ============================================================
CREATE TABLE exam_feedback (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    attempt_id          BIGINT      NOT NULL,
    student_id          BIGINT      NOT NULL,
    exam_id             BIGINT      NOT NULL,
    -- Star ratings (1-5, NULL = not rated)
    rating_overall      TINYINT     NULL CHECK (rating_overall BETWEEN 1 AND 5),
    rating_mcq          TINYINT     NULL CHECK (rating_mcq     BETWEEN 1 AND 5),
    rating_coding       TINYINT     NULL CHECK (rating_coding  BETWEEN 1 AND 5),
    rating_sql          TINYINT     NULL CHECK (rating_sql     BETWEEN 1 AND 5),
    rating_webdev       TINYINT     NULL CHECK (rating_webdev  BETWEEN 1 AND 5),
    rating_difficulty   TINYINT     NULL CHECK (rating_difficulty BETWEEN 1 AND 5),
    rating_interface    TINYINT     NULL CHECK (rating_interface  BETWEEN 1 AND 5),
    -- Checkbox issues (stored as JSON array)
    issues_reported     JSON        NULL,
    additional_comments TEXT        NULL,
    submitted_at        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uq_ef_attempt (attempt_id),
    KEY idx_ef_student (student_id),
    KEY idx_ef_exam    (exam_id),
    CONSTRAINT fk_ef_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempts(id) ON DELETE CASCADE  ON UPDATE CASCADE,
    CONSTRAINT fk_ef_student FOREIGN KEY (student_id) REFERENCES users(id)         ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_ef_exam    FOREIGN KEY (exam_id)    REFERENCES exams(id)          ON DELETE CASCADE  ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 15. CERTIFICATES  (issued by Head Admin for passed Final Exams)
-- ============================================================
CREATE TABLE certificates (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    cert_id         VARCHAR(50)     NOT NULL,              -- TN-YYYY-XXXXX-XXXX
    attempt_id      BIGINT          NOT NULL,
    student_id      BIGINT          NOT NULL,
    exam_id         BIGINT          NOT NULL,
    student_name    VARCHAR(150)    NOT NULL,
    exam_title      VARCHAR(300)    NOT NULL,
    percentage      DECIMAL(5,2)    NOT NULL,
    grade           VARCHAR(5)      NOT NULL,
    issued_by       BIGINT          NOT NULL,              -- FK → users.id (superadmin)
    issued_at       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uq_cert_id     (cert_id),
    UNIQUE KEY uq_cert_attempt (attempt_id),
    KEY idx_cert_student (student_id),
    KEY idx_cert_exam    (exam_id),
    CONSTRAINT fk_cert_attempt  FOREIGN KEY (attempt_id) REFERENCES exam_attempts(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_cert_student  FOREIGN KEY (student_id) REFERENCES users(id)         ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_cert_exam     FOREIGN KEY (exam_id)    REFERENCES exams(id)          ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_cert_issuer   FOREIGN KEY (issued_by)  REFERENCES users(id)         ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- 16. EMAIL_LOG  (simulated credential emails — needs real SMTP backend)
-- ============================================================
CREATE TABLE email_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    recipient_email VARCHAR(200)    NOT NULL,
    recipient_name  VARCHAR(150)    NOT NULL,
    role            ENUM('superadmin','faculty','student') NOT NULL,
    subject         VARCHAR(500)    NOT NULL,
    body            TEXT            NOT NULL,
    status          ENUM('pending','sent','failed','simulated') NOT NULL DEFAULT 'pending',
    sent_at         TIMESTAMP       NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    KEY idx_el_email (recipient_email),
    KEY idx_el_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ============================================================
-- SEED: default superadmin account
-- Password hash below is bcrypt of 'TestNexus@123' (cost 12)
-- Replace with real hash in production.
-- ============================================================
INSERT INTO users (id, name, email, password, role, must_change_password, can_edit_profile)
VALUES (1, 'TestNexus Head Admin', 'headadmin@testnexus.com',
        '$2a$12$PlaceholderBcryptHashForTestNexus123', 'superadmin', 0, 1);
