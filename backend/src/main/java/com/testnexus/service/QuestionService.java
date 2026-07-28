package com.testnexus.service;

import com.testnexus.dto.QuestionDto;
import com.testnexus.entity.Question;
import com.testnexus.entity.Question.QuestionType;
import com.testnexus.entity.User;
import com.testnexus.repository.QuestionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;

    public QuestionService(QuestionRepository questionRepository, ObjectMapper objectMapper) {
        this.questionRepository = questionRepository;
        this.objectMapper = objectMapper;
    }

    public List<QuestionDto.Response> getAll() {
        return questionRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<QuestionDto.Response> getByType(QuestionType type) {
        return questionRepository.findByType(type).stream().map(this::toResponse).toList();
    }

    public List<QuestionDto.Response> search(QuestionType type, String topic) {
        if (type != null && topic != null && !topic.isBlank()) return questionRepository.findByTypeAndTopicContainingIgnoreCase(type, topic).stream().map(this::toResponse).toList();
        if (type != null) return getByType(type);
        if (topic != null && !topic.isBlank()) return questionRepository.findByTopicContainingIgnoreCase(topic).stream().map(this::toResponse).toList();
        return getAll();
    }

    public QuestionDto.Response getById(Long id) { return toResponse(findOrThrow(id)); }

    public QuestionDto.Response create(QuestionDto.Request req, User author) {
        Question q = Question.builder()
                .type(req.getType()).topic(req.getTopic()).difficulty(req.getDifficulty()).marks(req.getMarks())
                .questionText(req.getQuestionText()).options(toJson(req.getOptions())).correctIndex(req.getCorrectIndex())
                .title(req.getTitle()).problemStatement(req.getProblemStatement())
                .tags(toJson(req.getTags())).examples(toJson(req.getExamples())).constraints(toJson(req.getConstraints()))
                .starterCode(toJson(req.getStarterCode())).testCases(toJson(req.getTestCases()))
                .expectedOutput(toJson(req.getExpectedOutput())).schemaInfo(toJson(req.getSchemaInfo())).seedDataSql(req.getSeedDataSql())
                .starterHtml(req.getStarterHtml()).criteria(toJson(req.getCriteria()))
                .createdBy(author).build();
        return toResponse(questionRepository.save(q));
    }

    public QuestionDto.Response update(Long id, QuestionDto.Request req) {
        Question q = findOrThrow(id);
        q.setTopic(req.getTopic()); q.setDifficulty(req.getDifficulty()); q.setMarks(req.getMarks());
        q.setQuestionText(req.getQuestionText()); q.setOptions(toJson(req.getOptions())); q.setCorrectIndex(req.getCorrectIndex());
        q.setTitle(req.getTitle()); q.setProblemStatement(req.getProblemStatement());
        q.setTags(toJson(req.getTags())); q.setExamples(toJson(req.getExamples())); q.setConstraints(toJson(req.getConstraints()));
        q.setStarterCode(toJson(req.getStarterCode())); q.setTestCases(toJson(req.getTestCases()));
        q.setExpectedOutput(toJson(req.getExpectedOutput())); q.setSchemaInfo(toJson(req.getSchemaInfo())); q.setSeedDataSql(req.getSeedDataSql());
        q.setStarterHtml(req.getStarterHtml()); q.setCriteria(toJson(req.getCriteria()));
        return toResponse(questionRepository.save(q));
    }

    public void delete(Long id) { questionRepository.delete(findOrThrow(id)); }

    private Question findOrThrow(Long id) {
        return questionRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Question not found: " + id));
    }

    public QuestionDto.Response toResponse(Question q) {
        return QuestionDto.Response.builder()
                .id(q.getId()).type(q.getType()).topic(q.getTopic()).difficulty(q.getDifficulty()).marks(q.getMarks())
                .questionText(q.getQuestionText()).options(toNode(q.getOptions())).correctIndex(q.getCorrectIndex())
                .title(q.getTitle()).problemStatement(q.getProblemStatement())
                .tags(toNode(q.getTags())).examples(toNode(q.getExamples())).constraints(toNode(q.getConstraints()))
                .starterCode(toNode(q.getStarterCode())).testCases(toNode(q.getTestCases()))
                .expectedOutput(toNode(q.getExpectedOutput())).schemaInfo(toNode(q.getSchemaInfo())).seedDataSql(q.getSeedDataSql())
                .starterHtml(q.getStarterHtml()).criteria(toNode(q.getCriteria()))
                .build();
    }

    /** Student-facing view: strips answer keys (correctIndex, testCase.exp, sql expectedOutput). */
    public QuestionDto.Response toStudentResponse(Question q) {
        return stripForStudent(toResponse(q));
    }

    /** Same stripping, applied to an already-built Response (e.g. after per-student option shuffling). */
    public QuestionDto.Response stripForStudent(QuestionDto.Response r) {
        r.setCorrectIndex(null);
        r.setExpectedOutput(null);
        if (r.getTestCases() != null && r.getTestCases().isArray()) {
            r.setTestCases(stripHiddenTestCases(r.getTestCases()));
        }
        return r;
    }

    private JsonNode stripHiddenTestCases(JsonNode testCases) {
        // Keep only non-hidden examples for the student view; grading still uses the full set server-side.
        var array = objectMapper.createArrayNode();
        testCases.forEach(tc -> { if (tc.has("hidden") && tc.get("hidden").asBoolean()) return; array.add(tc); });
        return array;
    }

    private String toJson(JsonNode node) {
        if (node == null || node.isNull()) return null;
        return node.toString();
    }

    private JsonNode toNode(String json) {
        if (json == null || json.isBlank()) return null;
        try { return objectMapper.readTree(json); } catch (Exception e) { return null; }
    }
}
