package com.testnexus.service;

import com.testnexus.entity.ActivityLog.EventType;
import com.testnexus.entity.ExamResult;
import com.testnexus.repository.ActivityLogRepository;
import com.testnexus.repository.ExamRepository;
import com.testnexus.repository.ExamResultRepository;
import com.testnexus.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    private final ExamResultRepository examResultRepository;
    private final ExamRepository examRepository;
    private final UserRepository userRepository;
    private final ActivityLogRepository activityLogRepository;

    public AnalyticsService(ExamResultRepository examResultRepository, ExamRepository examRepository,
                             UserRepository userRepository, ActivityLogRepository activityLogRepository) {
        this.examResultRepository = examResultRepository; this.examRepository = examRepository;
        this.userRepository = userRepository; this.activityLogRepository = activityLogRepository;
    }

    // ── Inner DTOs ────────────────────────────────────────────────────────────
    public static class ExamAnalytics {
        public Long examId; public String examTitle; public int totalSubmissions;
        public int passCount; public int failCount; public double passRate;
        public double averagePercentage; public int highestScore; public int lowestScore;
        public Map<String, Long> gradeDistribution; public Map<String, Long> scoreHistogram;
        public double averageTabSwitches; public int suspiciousSubmissions;
        public int totalTabSwitchEvents; public int totalFaceViolations;
        public List<StudentResultRow> studentResults;
    }

    public static class StudentResultRow {
        public Long studentId; public String studentName; public int totalScore;
        public int maxScore; public double percentage; public String grade;
        public boolean passed; public int tabSwitches; public String submitReason; public String submittedAt;
    }

    public static class DashboardStats {
        public int totalExams; public int totalStudents; public int totalSubmissions;
        public double overallPassRate; public List<RecentSubmission> recentSubmissions;
    }

    public static class RecentSubmission {
        public Long resultId; public String studentName; public String examTitle;
        public double percentage; public boolean passed; public String grade;
    }

    // ── Methods ───────────────────────────────────────────────────────────────
    public ExamAnalytics getExamAnalytics(Long examId) {
        List<ExamResult> results = examResultRepository.findByExamId(examId);
        ExamAnalytics a = new ExamAnalytics();
        a.examId = examId;
        if (results.isEmpty()) return a;
        a.examTitle = results.get(0).getExam().getTitle();
        long passCount = results.stream().filter(ExamResult::isPassed).count();
        a.totalSubmissions = results.size(); a.passCount = (int) passCount;
        a.failCount = results.size() - (int) passCount;
        a.passRate = round1(passCount * 100.0 / results.size());
        a.averagePercentage = round1(results.stream().mapToDouble(ExamResult::getPercentage).average().orElse(0));
        a.highestScore = results.stream().mapToInt(ExamResult::getTotalScore).max().orElse(0);
        a.lowestScore  = results.stream().mapToInt(ExamResult::getTotalScore).min().orElse(0);
        a.gradeDistribution = results.stream().collect(Collectors.groupingBy(ExamResult::getGrade, Collectors.counting()));
        a.scoreHistogram = buildScoreHistogram(results);
        a.averageTabSwitches = round1(results.stream().mapToInt(ExamResult::getTabSwitchCount).average().orElse(0));
        a.suspiciousSubmissions = (int) results.stream().filter(r -> r.getTabSwitchCount() > 0).count();
        var logs = activityLogRepository.findByExamId(examId);
        a.totalTabSwitchEvents = (int) logs.stream().filter(l -> l.getEventType() == EventType.TAB_SWITCH).count();
        a.totalFaceViolations  = (int) logs.stream().filter(l -> l.getEventType() == EventType.NO_FACE || l.getEventType() == EventType.MULTI_FACE).count();
        a.studentResults = results.stream().map(r -> {
            StudentResultRow row = new StudentResultRow();
            row.studentId = r.getStudent().getId(); row.studentName = r.getStudent().getName();
            row.totalScore = r.getTotalScore(); row.maxScore = r.getMaxScore();
            row.percentage = r.getPercentage(); row.grade = r.getGrade(); row.passed = r.isPassed();
            row.tabSwitches = r.getTabSwitchCount(); row.submitReason = r.getSubmitReason();
            row.submittedAt = r.getSubmittedAt() != null ? r.getSubmittedAt().toString() : "";
            return row;
        }).toList();
        return a;
    }

    public DashboardStats getDashboardStats() {
        DashboardStats s = new DashboardStats();
        s.totalExams    = (int) examRepository.count();
        s.totalStudents = (int) userRepository.findAll().stream().filter(u -> u.getRole().name().equals("ROLE_STUDENT")).count();
        s.totalSubmissions = (int) examResultRepository.count();
        long passed = examResultRepository.findAll().stream().filter(ExamResult::isPassed).count();
        s.overallPassRate = s.totalSubmissions > 0 ? round1(passed * 100.0 / s.totalSubmissions) : 0;
        s.recentSubmissions = examResultRepository.findAll().stream()
                .sorted(Comparator.comparing(ExamResult::getSubmittedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5).map(r -> { RecentSubmission rs = new RecentSubmission();
                    rs.resultId = r.getId(); rs.studentName = r.getStudent().getName();
                    rs.examTitle = r.getExam().getTitle(); rs.percentage = r.getPercentage();
                    rs.passed = r.isPassed(); rs.grade = r.getGrade(); return rs; }).toList();
        return s;
    }

    private Map<String, Long> buildScoreHistogram(List<ExamResult> results) {
        Map<String, Long> hist = new LinkedHashMap<>();
        for (int i = 0; i < 10; i++) hist.put(i * 10 + "-" + (i * 10 + 10), 0L);
        for (ExamResult r : results) {
            int bucket = Math.min((int)(r.getPercentage() / 10) * 10, 90);
            hist.merge(bucket + "-" + (bucket + 10), 1L, Long::sum);
        }
        return hist;
    }

    private double round1(double value) { return Math.round(value * 10.0) / 10.0; }
}
