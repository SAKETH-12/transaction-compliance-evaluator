package com.example.compliance.domain;

import java.util.List;
import java.util.Objects;

public record Rule(String id, String name, String field, Operator operator, String value, Severity severity) {
    public Rule {
        if (id == null || id.isBlank() || name == null || name.isBlank() || field == null || field.isBlank())
            throw new IllegalArgumentException("rule_id, rule_name and field are required");
        Objects.requireNonNull(operator); Objects.requireNonNull(severity);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("rule value is required: " + id);
        if (operator == Operator.IN && splitValues(value).isEmpty())
            throw new IllegalArgumentException("IN rule requires at least one value: " + id);
    }
    public List<String> values() { return splitValues(value); }
    private static List<String> splitValues(String value) {
        return java.util.Arrays.stream(value.split(",", -1)).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
