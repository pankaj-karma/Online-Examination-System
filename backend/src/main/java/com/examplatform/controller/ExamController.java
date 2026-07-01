package com.examplatform.controller;

import com.examplatform.dto.ApiResponse;
import com.examplatform.entity.Exam;
import com.examplatform.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class ExamController {

    private final ExamService examService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Exam>>> getExams() {
        List<Exam> exams = examService.getAllExams();
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Fetched all exams", exams));
    }
}