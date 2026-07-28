package com.testnexus.service;

import com.testnexus.entity.Question;
import com.testnexus.repository.QuestionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.*;

@Service
public class Judge0Service {
    private static final Logger log = LoggerFactory.getLogger(Judge0Service.class);
    private final WebClient.Builder webClientBuilder;
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;

    @Value("${judge0.base-url}") private String judge0BaseUrl;
    @Value("${judge0.api-key}") private String apiKey;
    @Value("${judge0.host}") private String judge0Host;

    public Judge0Service(WebClient.Builder webClientBuilder, QuestionRepository questionRepository, ObjectMapper objectMapper) {
        this.webClientBuilder = webClientBuilder; this.questionRepository = questionRepository; this.objectMapper = objectMapper;
    }

    public record JudgeResponse(int passed, int total, List<TestResult> results, String error) {}
    public record TestResult(boolean passed, String input, String expectedOutput, String actualOutput, String error, Integer statusId) {}
    private record TestCase(String inp, String exp, boolean hidden) {}

    public JudgeResponse runCode(Long questionId, String sourceCode, int languageId) {
        Question question = questionRepository.findById(questionId).orElseThrow(() -> new EntityNotFoundException("Question not found: " + questionId));
        List<TestCase> testCases = parseTestCases(question.getTestCases());
        if (testCases.isEmpty()) return new JudgeResponse(0, 0, List.of(), "No test cases defined");
        List<TestResult> results = new ArrayList<>();
        int passed = 0;
        for (TestCase tc : testCases) {
            TestResult result = submitAndPoll(sourceCode, languageId, tc.inp(), tc.exp());
            results.add(result);
            if (result.passed()) passed++;
        }
        return new JudgeResponse(passed, testCases.size(), results, null);
    }

    private TestResult submitAndPoll(String sourceCode, int languageId, String input, String expectedOutput) {
        WebClient client = webClientBuilder.baseUrl(judge0BaseUrl)
                .defaultHeader("X-RapidAPI-Key", apiKey).defaultHeader("X-RapidAPI-Host", judge0Host)
                .defaultHeader("Content-Type", "application/json").build();
        try {
            Map<String, Object> submission = new HashMap<>();
            submission.put("source_code", Base64.getEncoder().encodeToString(sourceCode.getBytes()));
            submission.put("language_id", languageId);
            if (input != null && !input.isBlank()) submission.put("stdin", Base64.getEncoder().encodeToString(input.getBytes()));
            if (expectedOutput != null) submission.put("expected_output", Base64.getEncoder().encodeToString(expectedOutput.getBytes()));
            Map<?, ?> submitResponse = client.post().uri("/submissions?base64_encoded=true&wait=false")
                    .bodyValue(submission).retrieve().bodyToMono(Map.class).block();
            if (submitResponse == null || !submitResponse.containsKey("token"))
                return new TestResult(false, input, expectedOutput, null, "Submission failed", null);
            String token = (String) submitResponse.get("token");
            for (int attempt = 0; attempt < 10; attempt++) {
                Thread.sleep(1000);
                Map<?, ?> result = client.get().uri("/submissions/" + token + "?base64_encoded=true")
                        .retrieve().bodyToMono(Map.class).block();
                if (result == null) continue;
                int statusId = ((Number) ((Map<?, ?>) result.get("status")).get("id")).intValue();
                if (statusId <= 2) continue;
                String actualOutput = decodeBase64Field(result, "stdout");
                String stderr = decodeBase64Field(result, "stderr");
                return new TestResult(statusId == 3, input, expectedOutput, actualOutput != null ? actualOutput.trim() : "", stderr, statusId);
            }
            return new TestResult(false, input, expectedOutput, null, "Timeout", null);
        } catch (Exception e) { log.error("Judge0 error: {}", e.getMessage()); return new TestResult(false, input, expectedOutput, null, e.getMessage(), null); }
    }

    private String decodeBase64Field(Map<?, ?> map, String field) {
        Object value = map.get(field);
        if (value == null) return null;
        try { return new String(Base64.getDecoder().decode(value.toString().trim())); } catch (Exception e) { return value.toString(); }
    }

    private List<TestCase> parseTestCases(String json) {
        if (json == null || json.isBlank()) return List.of();
        try { return objectMapper.readValue(json, new TypeReference<List<TestCase>>() {}); }
        catch (Exception e) { log.warn("Failed to parse test cases"); return List.of(); }
    }
}
