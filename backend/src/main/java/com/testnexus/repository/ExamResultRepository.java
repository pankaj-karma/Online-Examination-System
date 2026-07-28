package com.testnexus.repository;

import com.testnexus.entity.ExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {

    List<ExamResult> findByStudentId(Long studentId);

    List<ExamResult> findByExamId(Long examId);

    Optional<ExamResult> findByExamIdAndStudentId(Long examId, Long studentId);

    boolean existsByExamIdAndStudentId(Long examId, Long studentId);

    @Query("SELECT AVG(r.percentage) FROM ExamResult r WHERE r.exam.id = :examId")
    Double findAvgPercentageByExamId(@Param("examId") Long examId);

    @Query("SELECT COUNT(r) FROM ExamResult r WHERE r.exam.id = :examId AND r.passed = true")
    Long countPassedByExamId(@Param("examId") Long examId);

    Optional<ExamResult> findByCertId(String certId);
}
