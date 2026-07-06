package com.examplatform.service.interfaces;

import com.examplatform.entity.Exam;
import java.util.List;

public interface ExamService {
    Exam createExam(Exam exam);
    List<Exam> getAllExams();
    Exam getExamById(Long id);
    Exam updateExam(Long id, Exam examDetails);
    void deleteExam(Long id);
}