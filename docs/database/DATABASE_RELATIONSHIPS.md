# TestNexus — Entity Relationships

## Relationship Map

| Entity A | Relationship | Entity B | Notes |
|----------|-------------|----------|-------|
| User (superadmin) | Creates → | User (faculty/student) | Only Head Admin creates accounts |
| User (faculty) | Creates → | Question | Faculty build question bank |
| User (faculty) | Creates → | Exam | Faculty configure exams |
| User (superadmin) | Approves/Rejects → | Exam | Approval workflow |
| User (faculty) | Peer-reviews → | Exam | Faculty peer approval page |
| Exam | Contains → | Question | via exam_questions junction |
| User (student) | Submits → | ExamAttempt | One attempt per student per exam |
| ExamAttempt | Has → | AttemptMcqAnswer | Per-question MCQ selection |
| ExamAttempt | Has → | AttemptCodeSubmission | Per-coding-problem code |
| ExamAttempt | Has → | AttemptSqlSubmission | Per-SQL-problem query |
| ExamAttempt | Has → | AttemptWebSubmission | Per-WebDev-problem code |
| ExamAttempt | Has → | ExamFeedback | Post-exam feedback (1:1) |
| ExamAttempt | May have → | Certificate | Only for passed Final Exams |
| User (superadmin) | Issues → | Certificate | Manual issuance action |
| Question | Has → | QuestionTag | Many tags per coding question |
| Question | Has → | QuestionExample | Sample I/O for coding problems |
| Question | Has → | QuestionConstraint | Constraint strings |
| Question | Has → | QuestionTestCase | Automated test cases |
| System | Sends → | EmailLog | Credential delivery audit |

---

## Cardinalities

```
User (1) ──────────────── (N) Question           [created_by]
User (1) ──────────────── (N) Exam               [created_by]
User (1) ──────────────── (N) ExamAttempt        [student_id]
User (1) ──────────────── (N) Certificate        [issued_by]

Exam (1) ──────────────── (N) ExamQuestion       [exam_id]
Exam (N) ──────────────── (N) Question           [via exam_questions]
Exam (1) ──────────────── (N) ExamAttempt        [exam_id]
Exam (1) ──────────────── (N) ExamFeedback       [exam_id]

ExamAttempt (1) ──────── (N) AttemptMcqAnswer    [attempt_id]
ExamAttempt (1) ──────── (N) AttemptCodeSubmission [attempt_id]
ExamAttempt (1) ──────── (N) AttemptSqlSubmission [attempt_id]
ExamAttempt (1) ──────── (N) AttemptWebSubmission [attempt_id]
ExamAttempt (1) ──────── (1) ExamFeedback         [attempt_id, UNIQUE]
ExamAttempt (1) ──────── (1) Certificate          [attempt_id, UNIQUE]

Question (1) ─────────── (N) QuestionTag
Question (1) ─────────── (N) QuestionExample
Question (1) ─────────── (N) QuestionConstraint
Question (1) ─────────── (N) QuestionTestCase
```

---

## Textual ERD

```
┌─────────────────────────────────────────────────────────────────────┐
│                            USERS                                    │
│  id | name | email | password | role | must_change_password        │
│  can_edit_profile | dept | subject | roll_no | branch              │
└──┬────────────────┬────────────────────────┬────────────────────────┘
   │ (superadmin)   │ (faculty)              │ (student)
   │ creates        │ creates                │ attempts
   ▼                ▼                        ▼
┌─────────┐   ┌────────────────┐     ┌───────────────────────────────┐
│  USERS  │   │   QUESTIONS    │     │        EXAM_ATTEMPTS          │
│ faculty │   │ id | type      │◄────│ id | exam_id | student_id    │
│ student │   │ subj | topic   │     │ submit_reason | tab_count    │
└─────────┘   │ difficulty     │     │ face_violations | time_used  │
              │ marks          │     │ mcq_score/total | code_*     │
              │ [MCQ fields]   │     │ sql_* | web_* | pct | grade  │
              │ [Coding fields]│     │ pass | cert_issued | cert_id  │
              │ [SQL fields]   │     └──┬────────┬────────┬──────────┘
              │ [WebDev fields]│        │        │        │
              └──┬─────────────┘        ▼        ▼        ▼
                 │              ┌──────────┐ ┌──────────┐ ┌──────────┐
                 │ has          │MCQ       │ │CODE      │ │WEB       │
                 ▼              │ANSWERS   │ │SUBMISSIONS│ │SUBMISSIONS│
        ┌─────────────────┐     └──────────┘ └──────────┘ └──────────┘
        │question_tags    │         │
        │question_examples│         ▼
        │question_        │   ┌──────────────┐
        │  constraints    │   │SQL_SUBMISSIONS│
        │question_test_   │   └──────────────┘
        │  cases          │
        └─────────────────┘         ▼
                                ┌──────────────┐   ┌─────────────────┐
                                │EXAM_FEEDBACK  │   │  CERTIFICATES   │
                                │(1:1 attempt) │   │cert_id | issued │
                                └──────────────┘   └─────────────────┘

                    EXAMS
          ┌─────────────────────────────┐
          │ id | title | mode           │
          │ duration_minutes | status   │
          │ created_by (faculty)        │
          │ reviewed_by (superadmin)    │
          │ show_result | is_final_exam │
          │ webcam_enabled | randomize* │
          └──────────────┬──────────────┘
                         │ N:N via
                         ▼
                 ┌──────────────────┐
                 │  EXAM_QUESTIONS  │
                 │ exam_id | q_id   │
                 │ sort_order       │
                 └──────────────────┘

          ┌─────────────┐
          │  EMAIL_LOG  │
          │ credential  │
          │ emails sent │
          │ to new users│
          └─────────────┘
```

---

## Cascade Behaviour Summary

| Parent deleted | Child table | Behaviour |
|---------------|-------------|-----------|
| `users` (faculty) | `questions` | SET NULL (question remains, creator nulled) |
| `users` (faculty) | `exams` | RESTRICT (must reassign or delete exams first) |
| `users` (student) | `exam_attempts` | RESTRICT (preserve academic records) |
| `exams` | `exam_questions` | CASCADE (remove mappings) |
| `exams` | `exam_attempts` | CASCADE (remove results — caution in production) |
| `exams` | `exam_feedback` | CASCADE |
| `exam_attempts` | `attempt_mcq_answers` | CASCADE |
| `exam_attempts` | `attempt_code_submissions` | CASCADE |
| `exam_attempts` | `attempt_sql_submissions` | CASCADE |
| `exam_attempts` | `attempt_web_submissions` | CASCADE |
| `exam_attempts` | `exam_feedback` | CASCADE |
| `exam_attempts` | `certificates` | RESTRICT (cert outlives attempt deletion) |
| `questions` | `question_tags` | CASCADE |
| `questions` | `question_examples` | CASCADE |
| `questions` | `question_constraints` | CASCADE |
| `questions` | `question_test_cases` | CASCADE |
