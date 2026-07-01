package com.examplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.examplatform.entity.Exam;

public interface ExamRepository extends JpaRepository<Exam, Long> {
}