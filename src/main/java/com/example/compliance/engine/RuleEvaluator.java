package com.example.compliance.engine;

import com.example.compliance.domain.*;
import java.math.BigDecimal;
import java.util.*;

public final class RuleEvaluator {
    private final Map<String, FieldAccessor> accessors = Map.of(
        "transaction_id", tx -> tx.transactionId(),
        "timestamp.hour", tx -> Integer.toString(tx.utcHour()),
        "amount", tx -> tx.amount().toPlainString(),
        "currency", Transaction::currency,
        "country", Transaction::country,
        "customer_id", Transaction::customerId,
        "account_type", Transaction::accountType,
        "transaction_type", Transaction::transactionType
    );

    public List<Breach> evaluate(Transaction tx, List<Rule> rules) {
        return rules.stream().filter(rule -> matches(tx, rule))
            .map(rule -> new Breach(rule.id(), rule.severity()))
            .sorted(Comparator.comparing(Breach::ruleId)).toList();
    }

    private boolean matches(Transaction tx, Rule rule) {
        String actual = accessors.get(rule.field()).get(tx);
        return switch (rule.operator()) {
            case GT -> new BigDecimal(actual).compareTo(new BigDecimal(rule.value())) > 0;
            case LT -> new BigDecimal(actual).compareTo(new BigDecimal(rule.value())) < 0;
            case EQ -> actual.equals(rule.value());
            case NEQ -> !actual.equals(rule.value());
            case IN -> rule.values().contains(actual);
        };
    }
    @FunctionalInterface private interface FieldAccessor { String get(Transaction tx); }
}
