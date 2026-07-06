package com.examplatform.service.impl;

import com.examplatform.entity.Exam;
import com.examplatform.repository.ExamRepository;
import com.examplatform.service.interfaces.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;

    @Override
    public Exam createExam(Exam exam) {
        return examRepository.save(exam);
    }

    @Override
    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    @Override
    public Exam getExamById(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found with id: " + id));
    }

    @Override
    public Exam updateExam(Long id, Exam examDetails) {
        Exam existingExam = getExamById(id);
        
        // Map updated fields here based on your Exam entity properties
        // For example:
        // existingExam.setTitle(examDetails.getTitle());
        // existingExam.setDescription(examDetails.getDescription());
        
        return examRepository.save(existingExam);
    }

    @Override
    public void deleteExam(Long id) {
        Exam existingExam = getExamById(id);
        examRepository.delete(existingExam);
    }
}