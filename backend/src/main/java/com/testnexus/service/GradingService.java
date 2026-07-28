package com.testnexus.service;

import com.testnexus.dto.ExamDto;
import com.testnexus.entity.Exam;
import com.testnexus.entity.Question;
import com.testnexus.repository.QuestionRepository;
import com.testnexus.util.ShuffleUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GradingService {
    private static final Logger log = LoggerFactory.getLogger(GradingService.class);
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;
    private final SqlSandboxService sqlSandboxService;

    public GradingService(QuestionRepository questionRepository, ObjectMapper objectMapper, SqlSandboxService sqlSandboxService) {
        this.questionRepository = questionRepository;
        this.objectMapper = objectMapper;
        this.sqlSandboxService = sqlSandboxService;
    }

    public static class GradingResult {
        public int mcqScore, codingScore, sqlScore, webScore, totalScore, maxScore;
        public double percentage; public boolean passed; public String grade;
    }

    public GradingResult grade(Exam exam, ExamDto.SubmitRequest submission, Long studentId) {
        // Resolve the per-student question subset for randomize-count exams (show N of pool).
        List<Long> mcqIds = ShuffleUtil.resolveShownIds(studentId, parseIds(exam.getMcqQuestionIds()), exam.getRandomizeMcqCount());
        List<Long> codingIds = ShuffleUtil.resolveShownIds(studentId, parseIds(exam.getCodingQuestionIds()), exam.getRandomizeCodingCount());

        GradingResult result = new GradingResult();
        result.mcqScore    = gradeMcq(exam, submission, studentId, mcqIds);
        result.codingScore = gradeCoding(submission, codingIds);
        result.sqlScore    = gradeSql(exam, submission);
        result.webScore    = gradeWeb(exam, submission);
        result.totalScore  = result.mcqScore + result.codingScore + result.sqlScore + result.webScore;
        result.maxScore    = sumMarks(mcqIds) + sumMarks(codingIds)
                + sumMarks(parseIds(exam.getSqlQuestionIds())) + sumMarks(parseIds(exam.getWebDevQuestionIds()));
        result.percentage  = result.maxScore > 0 ? Math.round(result.totalScore * 1000.0 / result.maxScore) / 10.0 : 0.0;
        result.passed      = result.percentage >= 60.0;
        result.grade       = calcGrade(result.percentage);
        return result;
    }

    private int gradeMcq(Exam exam, ExamDto.SubmitRequest submission, Long studentId, List<Long> mcqIds) {
        if (submission.getMcqAnswers() == null) return 0;
        int score = 0;
        for (Long qId : mcqIds) {
            Integer selected = submission.getMcqAnswers().get(String.valueOf(qId));
            if (selected == null) continue;
            var qOpt = questionRepository.findById(qId);
            if (qOpt.isEmpty()) continue;
            Question q = qOpt.get();
            if (q.getCorrectIndex() == null) continue;
            // If options were shown shuffled (randomizeOpts), `selected` is a display-position
            // index — map it back to the original option index before comparing to the answer key.
            int actualIndex = selected;
            if (exam.isRandomizeOpts()) {
                int optionCount = countOptions(q.getOptions());
                if (optionCount > 0) actualIndex = ShuffleUtil.toOriginalIndex(studentId, qId, optionCount, selected);
            }
            if (q.getCorrectIndex().equals(actualIndex)) score += q.getMarks();
        }
        return score;
    }

    private int countOptions(String optionsJson) {
        if (optionsJson == null || optionsJson.isBlank()) return 0;
        try { JsonNode node = objectMapper.readTree(optionsJson); return node.isArray() ? node.size() : 0; }
        catch (Exception e) { return 0; }
    }

    private int gradeCoding(ExamDto.SubmitRequest submission, List<Long> codingIds) {
        if (submission.getCodeResults() == null) return 0;
        int score = 0;
        for (Long qId : codingIds) {
            ExamDto.CodeResult cr = submission.getCodeResults().get(String.valueOf(qId));
            if (cr == null || cr.getTotal() == 0) continue;
            var qOpt = questionRepository.findById(qId);
            if (qOpt.isEmpty()) continue;
            score += (int) Math.round((double) cr.getPassed() / cr.getTotal() * qOpt.get().getMarks());
        }
        return score;
    }

    // Re-executes each submitted SQL query server-side and grades against expectedOutput.
    private int gradeSql(Exam exam, ExamDto.SubmitRequest submission) {
        if (submission.getSqlQueries() == null) return 0;
        int score = 0;
        for (Long qId : parseIds(exam.getSqlQuestionIds())) {
            String query = submission.getSqlQueries().get(String.valueOf(qId));
            if (query == null || query.isBlank()) continue;
            var qOpt = questionRepository.findById(qId);
            if (qOpt.isEmpty()) continue;
            Question q = qOpt.get();
            boolean correct = sqlSandboxService.runAndCheck(q.getSeedDataSql(), q.getExpectedOutput(), query);
            if (correct) score += q.getMarks();
        }
        return score;
    }

    private int gradeWeb(Exam exam, ExamDto.SubmitRequest submission) {
        if (submission.getWebResults() == null) return 0;
        int score = 0;
        for (Long qId : parseIds(exam.getWebDevQuestionIds())) {
            Boolean submitted = submission.getWebResults().get(String.valueOf(qId));
            if (submitted == null || !submitted) continue;
            var qOpt = questionRepository.findById(qId);
            if (qOpt.isEmpty()) continue;
            score += qOpt.get().getMarks();
        }
        return score;
    }

    private int sumMarks(List<Long> ids) {
        return ids.stream().flatMap(id -> questionRepository.findById(id).stream()).mapToInt(Question::getMarks).sum();
    }

    private List<Long> parseIds(String json) {
        if (json == null || json.isBlank()) return List.of();
        try { return objectMapper.readValue(json, new TypeReference<List<Long>>() {}); }
        catch (Exception e) { log.warn("Failed to parse IDs: {}", json); return List.of(); }
    }

    private String calcGrade(double pct) {
        if (pct >= 90) return "A+"; if (pct >= 80) return "A"; if (pct >= 70) return "B";
        if (pct >= 60) return "C"; return "F";
    }
}
