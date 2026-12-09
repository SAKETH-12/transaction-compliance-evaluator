package com.example.compliance.domain;
import java.util.List;
public record EvaluationResult(String transactionId, List<Breach> breaches) {
    public EvaluationResult { breaches = List.copyOf(breaches); }
}
