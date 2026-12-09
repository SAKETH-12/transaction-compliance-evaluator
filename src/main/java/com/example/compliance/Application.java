package com.example.compliance;

import com.example.compliance.io.InputReader;
import com.example.compliance.engine.ComplianceService;
import com.example.compliance.engine.RuleEvaluator;
import com.example.compliance.output.ConsoleReportWriter;
import java.nio.file.Path;
import java.util.concurrent.Executors;

public final class Application {
    private Application() {}
    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Usage: java -jar transaction-compliance-evaluator.jar <transactions.json> <rules.csv>");
            System.exit(2);
        }
        try {
            var reader = new InputReader();
            var transactions = reader.readTransactions(Path.of(args[0]));
            var rules = reader.readRules(Path.of(args[1]));
            int workers = Math.max(1, Math.min(Runtime.getRuntime().availableProcessors(), 8));
            try (var executor = Executors.newFixedThreadPool(workers)) {
                var service = new ComplianceService(new RuleEvaluator(), executor);
                new ConsoleReportWriter().write(service.evaluate(transactions, rules), System.out);
            }
        } catch (Exception e) {
            System.err.println("Unable to evaluate input: " + e.getMessage());
            System.exit(1);
        }
    }
}
