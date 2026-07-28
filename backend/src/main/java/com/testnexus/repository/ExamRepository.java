package com.testnexus.repository;

import com.testnexus.entity.Exam;
import com.testnexus.entity.Exam.ExamStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByStatus(ExamStatus status);
    List<Exam> findByStatusIn(List<ExamStatus> statuses);
    List<Exam> findByCreatedById(Long facultyId);
    // Peer-approval queue: any faculty can approve any pending exam, INCLUDING their own by default
    // (see reducer/FacultyPeerApprovals — approval logic defaults to inclusive, not peer-only).
    List<Exam> findByStatusOrderByCreatedAtAsc(ExamStatus status);
}
