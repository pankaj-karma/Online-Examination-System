package com.testnexus.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

// Per-request SQL sandbox: seeds a disposable H2 instance from a question's seedDataSql,
// blocks destructive statements, and executes the student's query for real grading/preview.
@Service
public class SqlSandboxService {
    private static final Logger log = LoggerFactory.getLogger(SqlSandboxService.class);
    private static final int MAX_ROWS = 100;

    // Read-only queries only — seedDataSql (DDL/DML) is faculty-authored and trusted, so it
    // isn't checked; only the student's submitted query passes through this filter.
    private static final Pattern BLOCKED_STATEMENT = Pattern.compile(
            "\\b(DROP|DELETE|TRUNCATE|CREATE|ALTER|INSERT|UPDATE|GRANT|REVOKE|EXEC|EXECUTE|CALL|MERGE|REPLACE)\\b",
            Pattern.CASE_INSENSITIVE);

    private final ObjectMapper objectMapper;

    public SqlSandboxService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public record SqlResult(List<Map<String, Object>> rows, String error) {
        public static SqlResult ofError(String message) { return new SqlResult(List.of(), message); }
    }

    // Runs a query against a fresh sandbox seeded from seedDataSql — shared by live "Run
    // Query" preview and server-side grading.
    public SqlResult run(String seedDataSql, String studentQuery) {
        if (studentQuery == null || studentQuery.isBlank())
            return SqlResult.ofError("No query provided.");
        if (BLOCKED_STATEMENT.matcher(studentQuery).find())
            return SqlResult.ofError("Only SELECT queries are allowed in this sandbox.");

        String dbName = "sqlgrade_" + UUID.randomUUID().toString().replace("-", "");
        // Unique per-request DB name, torn down immediately on connection close.
        String url = "jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=0;MODE=MySQL";
        try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
            if (seedDataSql != null && !seedDataSql.isBlank()) {
                try (Statement setup = conn.createStatement()) {
                    for (String stmt : splitStatements(seedDataSql)) setup.execute(stmt);
                }
            }
            try (Statement query = conn.createStatement();
                 ResultSet rs = query.executeQuery(studentQuery)) {
                return new SqlResult(toRows(rs), null);
            }
        } catch (SQLException e) {
            log.debug("SQL sandbox execution failed: {}", e.getMessage());
            return SqlResult.ofError(e.getMessage());
        }
    }

    // Runs the query and grades it against expectedOutput — used by GradingService.
    public boolean runAndCheck(String seedDataSql, String expectedOutputJson, String studentQuery) {
        SqlResult result = run(seedDataSql, studentQuery);
        if (result.error() != null) return false;
        List<Map<String, Object>> expected = parseExpected(expectedOutputJson);
        return rowsMatch(result.rows(), expected);
    }

    private List<Map<String, Object>> parseExpected(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception e) {
            log.warn("Failed to parse expectedOutput for SQL grading: {}", e.getMessage());
            return List.of();
        }
    }

    // Order-insensitive, case/type-tolerant row comparison.
    private boolean rowsMatch(List<Map<String, Object>> actual, List<Map<String, Object>> expected) {
        if (actual.size() != expected.size()) return false;
        List<String> actualSigs = actual.stream().map(this::normalizeRow).sorted().toList();
        List<String> expectedSigs = expected.stream().map(this::normalizeRow).sorted().toList();
        return actualSigs.equals(expectedSigs);
    }

    private String normalizeRow(Map<String, Object> row) {
        return row.entrySet().stream()
                .map(en -> en.getKey().toLowerCase(Locale.ROOT) + "=" + normalizeValue(en.getValue()))
                .sorted()
                .collect(Collectors.joining("|"));
    }

    private String normalizeValue(Object v) {
        if (v == null) return "null";
        if (v instanceof Number n) return String.valueOf(n.doubleValue());
        return String.valueOf(v).trim();
    }

    private List<Map<String, Object>> toRows(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int cols = meta.getColumnCount();
        List<Map<String, Object>> rows = new ArrayList<>();
        while (rs.next() && rows.size() < MAX_ROWS) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= cols; i++) row.put(meta.getColumnLabel(i), rs.getObject(i));
            rows.add(row);
        }
        return rows;
    }

    // Statement split on ';' — fine for trusted, faculty-authored seedDataSql.
    private List<String> splitStatements(String sql) {
        return Arrays.stream(sql.split(";"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
