package com.example.compliance.engine;

import com.example.compliance.domain.*;
import java.util.*;
import java.util.concurrent.*;

public final class ComplianceService {
    private final RuleEvaluator evaluator;
    private final ExecutorService executor;
    public ComplianceService(RuleEvaluator evaluator, ExecutorService executor) {
        this.evaluator = Objects.requireNonNull(evaluator); this.executor = Objects.requireNonNull(executor);
    }
    public List<EvaluationResult> evaluate(List<Transaction> transactions, List<Rule> rules) {
        List<Callable<EvaluationResult>> tasks = transactions.stream().<Callable<EvaluationResult>>map(tx ->
            () -> new EvaluationResult(tx.transactionId(), evaluator.evaluate(tx, rules))).toList();
        try {
            // invokeAll returns futures in task-submission order: output remains input-ordered.
            List<Future<EvaluationResult>> futures = executor.invokeAll(tasks);
            List<EvaluationResult> results = new ArrayList<>(futures.size());
            for (Future<EvaluationResult> future : futures) results.add(future.get());
            return List.copyOf(results);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new EvaluationException("Evaluation interrupted", ex);
        } catch (ExecutionException ex) {
            throw new EvaluationException("Unexpected rule evaluation failure", ex.getCause());
        }
    }
}
