package com.testnexus.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Question bank entry. type-specific fields are stored as TEXT (JSON strings)
 * since each of the 4 question types (MCQ, CODING, SQL, WEBDEV) has a very
 * different shape (see TestNexus src/data/data.json for reference payloads).
 * Service layer serializes/deserializes with Jackson into the matching DTO.
 */
@Entity
@Table(name = "questions")
public class Question {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private QuestionType type;
    @Column(nullable = false) private String topic; // "subj" in TestNexus (Math, CS, DB, Web...)
    @Enumerated(EnumType.STRING) private Difficulty difficulty;
    private int marks;

    // --- MCQ ---
    @Column(columnDefinition = "TEXT") private String questionText; // "q"
    @Column(columnDefinition = "TEXT") private String options;      // JSON array, "opts"
    private Integer correctIndex;                                   // "ans"

    // --- CODING ---
    private String title;
    @Column(columnDefinition = "TEXT") private String problemStatement; // "desc"
    @Column(columnDefinition = "TEXT") private String tags;             // JSON array
    @Column(columnDefinition = "TEXT") private String examples;         // JSON array [{inp,out}]
    @Column(columnDefinition = "TEXT") private String constraints;      // JSON array of strings
    @Column(columnDefinition = "TEXT") private String starterCode;      // JSON map lang->code (falls back to codeStarters)
    @Column(columnDefinition = "TEXT") private String testCases;        // JSON array [{inp,exp}]

    // --- SQL ---
    @Column(columnDefinition = "TEXT") private String expectedOutput; // JSON array of row objects
    @Column(columnDefinition = "TEXT") private String schemaInfo;     // JSON: table -> [{col,type}]
    @Column(columnDefinition = "TEXT") private String seedDataSql;    // DDL+DML to build the sandbox table for grading

    // --- WEBDEV ---
    @Column(columnDefinition = "TEXT") private String starterHtml;
    @Column(columnDefinition = "TEXT") private String criteria; // JSON array of strings, grading checklist

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "created_by")
    private User createdBy;
    @Column(name = "created_at") private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;

    public Question() {}
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final Question q = new Question();
        public Builder type(QuestionType t) { q.type = t; return this; }
        public Builder topic(String t) { q.topic = t; return this; }
        public Builder difficulty(Difficulty d) { q.difficulty = d; return this; }
        public Builder marks(int m) { q.marks = m; return this; }
        public Builder questionText(String s) { q.questionText = s; return this; }
        public Builder options(String s) { q.options = s; return this; }
        public Builder correctIndex(Integer i) { q.correctIndex = i; return this; }
        public Builder title(String s) { q.title = s; return this; }
        public Builder problemStatement(String s) { q.problemStatement = s; return this; }
        public Builder tags(String s) { q.tags = s; return this; }
        public Builder examples(String s) { q.examples = s; return this; }
        public Builder constraints(String s) { q.constraints = s; return this; }
        public Builder starterCode(String s) { q.starterCode = s; return this; }
        public Builder testCases(String s) { q.testCases = s; return this; }
        public Builder expectedOutput(String s) { q.expectedOutput = s; return this; }
        public Builder schemaInfo(String s) { q.schemaInfo = s; return this; }
        public Builder seedDataSql(String s) { q.seedDataSql = s; return this; }
        public Builder starterHtml(String s) { q.starterHtml = s; return this; }
        public Builder criteria(String s) { q.criteria = s; return this; }
        public Builder createdBy(User u) { q.createdBy = u; return this; }
        public Question build() { return q; }
    }

    public Long getId() { return id; }
    public QuestionType getType() { return type; }
    public void setType(QuestionType type) { this.type = type; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }
    public int getMarks() { return marks; }
    public void setMarks(int marks) { this.marks = marks; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
    public Integer getCorrectIndex() { return correctIndex; }
    public void setCorrectIndex(Integer correctIndex) { this.correctIndex = correctIndex; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getProblemStatement() { return problemStatement; }
    public void setProblemStatement(String problemStatement) { this.problemStatement = problemStatement; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getExamples() { return examples; }
    public void setExamples(String examples) { this.examples = examples; }
    public String getConstraints() { return constraints; }
    public void setConstraints(String constraints) { this.constraints = constraints; }
    public String getStarterCode() { return starterCode; }
    public void setStarterCode(String starterCode) { this.starterCode = starterCode; }
    public String getTestCases() { return testCases; }
    public void setTestCases(String testCases) { this.testCases = testCases; }
    public String getExpectedOutput() { return expectedOutput; }
    public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }
    public String getSchemaInfo() { return schemaInfo; }
    public void setSchemaInfo(String schemaInfo) { this.schemaInfo = schemaInfo; }
    public String getSeedDataSql() { return seedDataSql; }
    public void setSeedDataSql(String seedDataSql) { this.seedDataSql = seedDataSql; }
    public String getStarterHtml() { return starterHtml; }
    public void setStarterHtml(String starterHtml) { this.starterHtml = starterHtml; }
    public String getCriteria() { return criteria; }
    public void setCriteria(String criteria) { this.criteria = criteria; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public enum QuestionType { MCQ, CODING, SQL, WEBDEV }
    public enum Difficulty { Easy, Medium, Hard }
}
