package com.testnexus.controller;

import com.testnexus.entity.Question;
import com.testnexus.repository.QuestionRepository;
import com.testnexus.service.SqlSandboxService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

// Executes student SQL against a real H2 sandbox for the live "Run Query" preview.
@RestController
@RequestMapping("/api/sql")
@PreAuthorize("hasAuthority('ROLE_STUDENT')")
public class SqlController {
    private final SqlSandboxService sqlSandboxService;
    private final QuestionRepository questionRepository;

    public SqlController(SqlSandboxService sqlSandboxService, QuestionRepository questionRepository) {
        this.sqlSandboxService = sqlSandboxService;
        this.questionRepository = questionRepository;
    }

    @PostMapping("/run")
    public ResponseEntity<?> run(@RequestBody Map<String, Object> body) {
        Object qIdRaw = body.get("questionId");
        String query = (String) body.get("query");
        if (qIdRaw == null) return ResponseEntity.badRequest().body(Map.of("error", "questionId is required"));
        if (query == null || query.isBlank()) return ResponseEntity.badRequest().body(Map.of("error", "A SQL query is required"));

        Question question = questionRepository.findById(Long.valueOf(qIdRaw.toString()))
                .orElseThrow(() -> new EntityNotFoundException("Question not found: " + qIdRaw));
        SqlSandboxService.SqlResult result = sqlSandboxService.run(question.getSeedDataSql(), query);
        return ResponseEntity.ok(Map.of("rows", result.rows(), "error", result.error() == null ? "" : result.error()));
    }
}
