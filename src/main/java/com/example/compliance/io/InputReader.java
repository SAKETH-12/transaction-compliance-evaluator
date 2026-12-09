package com.example.compliance.io;

import com.example.compliance.domain.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.csv.*;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.OffsetDateTime;
import java.util.*;

public final class InputReader {
    private final ObjectMapper mapper = new ObjectMapper();

    public List<Transaction> readTransactions(Path path) throws IOException {
        JsonNode root = mapper.readTree(path.toFile());
        JsonNode array = root == null ? null : root.get("transactions");
        if (array == null || !array.isArray()) throw new IOException("JSON must contain a 'transactions' array");
        List<Transaction> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        int row = 0;
        for (JsonNode node : array) {
            row++;
            try {
                Transaction tx = new Transaction(text(node, "transaction_id"),
                    OffsetDateTime.parse(text(node, "timestamp")), decimal(node, "amount"),
                    text(node, "currency"), text(node, "country"), text(node, "customer_id"),
                    text(node, "account_type"), text(node, "transaction_type"));
                if (!ids.add(tx.transactionId())) throw new IllegalArgumentException("duplicate transaction_id " + tx.transactionId());
                result.add(tx);
            } catch (RuntimeException ex) {
                System.err.printf("Skipping invalid transaction at array index %d: %s%n", row - 1, ex.getMessage());
            }
        }
        return List.copyOf(result);
    }

    public List<Rule> readRules(Path path) throws IOException {
        List<Rule> rules = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        try (Reader in = Files.newBufferedReader(path, StandardCharsets.UTF_8);
             CSVParser parser = CSVParser.builder().setReader(in).setFormat(
                 CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true)
                     .setTrim(true).setIgnoreEmptyLines(true).get()).get()) {
            Set<String> required = Set.of("rule_id", "rule_name", "field", "operator", "value", "severity");
            if (!parser.getHeaderMap().keySet().containsAll(required))
                throw new IOException("Rules CSV is missing required headers: " + required);
            for (CSVRecord row : parser) {
                try {
                    Rule rule = new Rule(row.get("rule_id"), row.get("rule_name"), row.get("field"),
                        Operator.parse(row.get("operator")), row.get("value"),
                        Severity.valueOf(row.get("severity").toUpperCase(Locale.ROOT)));
                    if (!ids.add(rule.id())) throw new IllegalArgumentException("duplicate rule_id " + rule.id());
                    validateField(rule.field());
                    if ((rule.operator() == Operator.GT || rule.operator() == Operator.LT) && !rule.field().equals("amount") && !rule.field().equals("timestamp.hour"))
                        throw new IllegalArgumentException("numeric operator only supported for amount or timestamp.hour");
                    if (rule.field().equals("amount") || rule.field().equals("timestamp.hour")) new BigDecimal(rule.value());
                    rules.add(rule);
                } catch (RuntimeException ex) {
                    throw new IOException("Invalid rule at CSV record " + row.getRecordNumber() + ": " + ex.getMessage(), ex);
                }
            }
        }
        rules.sort(Comparator.comparing(Rule::id));
        return List.copyOf(rules);
    }

    private static void validateField(String field) {
        if (!Set.of("transaction_id", "timestamp.hour", "amount", "currency", "country",
            "customer_id", "account_type", "transaction_type").contains(field))
            throw new IllegalArgumentException("Unsupported field: " + field);
    }
    private static String text(JsonNode node, String field) {
        JsonNode v = node == null ? null : node.get(field);
        if (v == null || !v.isTextual()) throw new IllegalArgumentException("missing/non-string " + field);
        return v.asText();
    }
    private static BigDecimal decimal(JsonNode node, String field) {
        JsonNode v = node == null ? null : node.get(field);
        if (v == null || !v.isNumber()) throw new IllegalArgumentException("missing/non-numeric " + field);
        return v.decimalValue();
    }
}
