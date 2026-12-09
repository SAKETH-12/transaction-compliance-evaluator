package com.example.compliance.domain;
import java.util.Arrays;
public enum Operator {
    GT, LT, EQ, NEQ, IN;
    public static Operator parse(String raw) {
        return Arrays.stream(values()).filter(v -> v.name().equalsIgnoreCase(raw.trim()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Unsupported operator: " + raw));
    }
}
