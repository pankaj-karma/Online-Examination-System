# TestNexus — Database Tables

## Table Overview

| # | Table Name | Purpose |
|---|-----------|---------|
| 1 | `users` | All platform users: superadmin, faculty, students |
| 2 | `questions` | Polymorphic question bank: MCQ, Coding, SQL, WebDev |
| 3 | `question_tags` | Tags for coding questions (many per question) |
| 4 | `question_examples` | Sample input/output pairs for coding questions |
| 5 | `question_constraints` | Constraint strings for coding problems |
| 6 | `question_test_cases` | Automated test cases for coding problems |
| 7 | `exams` | Exam metadata, settings, and approval status |
| 8 | `exam_questions` | Junction table — which questions belong to each exam |
| 9 | `exam_attempts` | One row per student per submitted exam attempt |
| 10 | `attempt_mcq_answers` | Per-question MCQ selections for each attempt |
| 11 | `attempt_code_submissions` | Per-coding-problem code for each attempt |
| 12 | `attempt_sql_submissions` | Per-SQL-problem query for each attempt |
| 13 | `attempt_web_submissions` | Per-webdev-problem HTML/CSS/JS for each attempt |
| 14 | `exam_feedback` | Post-exam student feedback (ratings + comments) |
| 15 | `certificates` | Certificates issued by Head Admin for Final Exams |
| 16 | `email_log` | Log of credential emails sent to new users |

---

## 1. `users`

**Purpose:** Central identity store. Covers all three roles — superadmin (Head Admin), faculty, and student. No self-registration exists; only the superadmin creates accounts.

**Primary Key:** `id` (BIGINT AUTO_INCREMENT)

**Unique Constraints:** `email`

**Role-specific columns:**
- Faculty: `dept`, `subject`
- Student: `roll_no`, `branch`
- All non-superadmin: `can_edit_profile` (toggled by superadmin), `must_change_password`

**Indexes:** `role`, `email` (unique)

---

## 2. `questions`

**Purpose:** Polymorphic question bank. A single table stores all four question types (MCQ, Coding, SQL, WebDev) with nullable type-specific columns. The `type` column acts as the discriminator.

**Primary Key:** `id` (VARCHAR(50)) — string to match frontend's mixed ID scheme (`1`, `c1`, `s1`, `w1`)

**Foreign Keys:** `created_by → users.id`

**Discriminated columns:**
- MCQ: `question_text`, `option_a–d`, `correct_option`
- Coding/SQL/WebDev: `title`, `description`
- SQL: `schema_definition` (JSON), `expected_output` (JSON), `sample_answer`
- WebDev: `starter_html`, `criteria` (JSON)
- Coding: `starter_html` (reused as starter code template)

**Indexes:** `type`, `subj`, `created_by`

---

## 3. `question_tags`

**Purpose:** Many-to-one tags for coding questions (e.g. "Array", "Hash Map").

**Primary Key:** `id`

**Foreign Keys:** `question_id → questions.id` (CASCADE DELETE)

---

## 4. `question_examples`

**Purpose:** Sample input/output pairs shown on coding problem description panels.

**Primary Key:** `id`

**Foreign Keys:** `question_id → questions.id` (CASCADE DELETE)

**Notes:** `sort_order` preserves display order.

---

## 5. `question_constraints`

**Purpose:** Constraint strings displayed under coding problem descriptions (e.g. "2 ≤ nums.length ≤ 10⁴").

**Primary Key:** `id`

**Foreign Keys:** `question_id → questions.id` (CASCADE DELETE)

---

## 6. `question_test_cases`

**Purpose:** Automated test cases for coding problems. The frontend runs them client-side during exams; the backend should run them server-side for actual grading.

**Primary Key:** `id`

**Foreign Keys:** `question_id → questions.id` (CASCADE DELETE)

**Notes:** `is_hidden` flag allows hidden judge test cases beyond the visible ones.

---

## 7. `exams`

**Purpose:** All exam configurations. Faculty create exams → submit for approval → superadmin approves/rejects → students see only `active` exams.

**Primary Key:** `id`

**Foreign Keys:**
- `created_by → users.id` (RESTRICT DELETE — can't delete faculty with exams)
- `reviewed_by → users.id` (SET NULL on delete)

**Status state machine:** `draft → pending_approval → active | rejected`; `active → closed`

**Key columns:** `mode`, `duration_minutes`, `exam_date`, `start_time`, `end_time`, `show_result`, `is_final_exam`, `webcam_enabled`, `randomize_questions`, `randomize_options`

**Indexes:** `status`, `created_by`, `reviewed_by`

---

## 8. `exam_questions`

**Purpose:** Resolves which questions belong to which exam with a defined order. When an exam is loaded, questions are fetched via this junction.

**Primary Key:** `id`

**Unique Constraint:** `(exam_id, question_id)` — no duplicate questions per exam

**Foreign Keys:** Both sides CASCADE DELETE so deleting an exam or question removes the mapping.

---

## 9. `exam_attempts`

**Purpose:** Core result record. One row per student submission. Stores denormalized scores for all four sections plus integrity/proctoring metadata.

**Primary Key:** `id`

**Foreign Keys:**
- `exam_id → exams.id` (CASCADE DELETE — delete exam removes all attempts)
- `student_id → users.id` (RESTRICT — can't delete student with attempts)

**Score columns:** `mcq_score/total`, `code_score/total`, `sql_score/total`, `web_score/total`, `total_score`, `grand_total`, `percentage`, `grade`, `pass`

**Proctoring columns:** `tab_count`, `face_no_face_count`, `face_multi_count`, `submit_reason`, `time_used_seconds`

**Certificate columns:** `certificate_issued`, `cert_id`, `cert_issued_date`

**Indexes:** `exam_id`, `student_id`, `cert_id`

---

## 10. `attempt_mcq_answers`

**Purpose:** Stores the student's selected option for every MCQ question in an attempt. Enables per-question answer review (shown in My Results and Admin answer sheet view).

**Primary Key:** `id`

**Unique Constraint:** `(attempt_id, question_id)` — one answer row per question per attempt

**Foreign Keys:** `attempt_id` CASCADE, `question_id` RESTRICT

**Columns:** `selected_option` (0–3 or NULL for skipped), `is_correct`, `marked_review`

---

## 11. `attempt_code_submissions`

**Purpose:** Stores the final code submitted for each coding problem in an attempt. Supports multiple languages per problem (student can switch language).

**Primary Key:** `id`

**Foreign Keys:** Both CASCADE

**Columns:** `language` (ENUM), `code_content`, `is_submitted`, `test_results` (JSON array of pass/fail)

---

## 12. `attempt_sql_submissions`

**Purpose:** Stores the SQL query written for each SQL problem in an attempt.

**Primary Key:** `id`

**Foreign Keys:** Both CASCADE

**Columns:** `sql_content`, `is_submitted`, `run_result` (JSON with rows and error)

---

## 13. `attempt_web_submissions`

**Purpose:** Stores HTML, CSS, and JS for each WebDev problem in an attempt.

**Primary Key:** `id`

**Foreign Keys:** Both CASCADE

**Columns:** `html_content`, `css_content`, `js_content`, `is_submitted`

---

## 14. `exam_feedback`

**Purpose:** Post-exam student feedback captured on the feedback screen after submission. Includes star ratings for multiple dimensions and checkbox issue reporting.

**Primary Key:** `id`

**Unique Constraint:** `attempt_id` — one feedback per attempt

**Foreign Keys:** `attempt_id` CASCADE, `student_id` RESTRICT, `exam_id` CASCADE

**Columns:** `rating_overall`, `rating_mcq`, `rating_coding`, `rating_sql`, `rating_webdev`, `rating_difficulty`, `rating_interface` (all TINYINT 1–5), `issues_reported` (JSON array), `additional_comments`

---

## 15. `certificates`

**Purpose:** Issued by the superadmin for students who passed a Final Exam. Students can view their certificates on the My Certificates page.

**Primary Key:** `id`

**Unique Constraints:** `cert_id` (e.g. TN-2026-K3J9F-A1F9), `attempt_id` (one cert per attempt)

**Foreign Keys:** All RESTRICT (preserve audit trail)

**Columns:** `cert_id`, `student_name`, `exam_title`, `percentage`, `grade`, `issued_by`, `issued_at`

---

## 16. `email_log`

**Purpose:** Audit log for credential emails sent to newly created faculty and student accounts. Currently simulated client-side; backend must replace with real SMTP delivery.

**Primary Key:** `id`

**Indexes:** `recipient_email`, `status`

**Columns:** `recipient_email`, `recipient_name`, `role`, `subject`, `body`, `status` (pending/sent/failed/simulated), `sent_at`
