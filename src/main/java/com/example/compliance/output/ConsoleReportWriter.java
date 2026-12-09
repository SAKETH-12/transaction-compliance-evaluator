package com.example.compliance.output;

import com.example.compliance.domain.*;
import java.io.PrintStream;
import java.util.stream.Collectors;

public final class ConsoleReportWriter {
    public void write(Iterable<EvaluationResult> results, PrintStream out) {
        out.println("Transaction    Breached Rules");
        for (EvaluationResult result : results) {
            String breaches = result.breaches().isEmpty() ? "none" : result.breaches().stream()
                .map(b -> b.ruleId() + " (" + b.severity() + ")").collect(Collectors.joining(", "));
            out.printf("%s    %s%n", result.transactionId(), breaches);
        }
    }
}
