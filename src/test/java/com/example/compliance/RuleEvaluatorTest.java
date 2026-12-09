package com.example.compliance;

import com.example.compliance.domain.*;
import com.example.compliance.engine.RuleEvaluator;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RuleEvaluatorTest {
    private final RuleEvaluator evaluator = new RuleEvaluator();
    private Transaction tx(String amount, String timestamp, String country) {
        return new Transaction("T1", OffsetDateTime.parse(timestamp), new BigDecimal(amount),
            "USD", country, "C1", "BUSINESS", "WIRE_TRANSFER");
    }
    @Test void evaluatesStrictNumericComparisonsAndStringOperators() {
        var t = tx("10000", "2024-01-15T23:00:00Z", "IR");
        var rules = List.of(
            new Rule("R1","large","amount",Operator.GT,"10000",Severity.HIGH),
            new Rule("R2","country","country",Operator.IN,"IR,KP",Severity.HIGH),
            new Rule("R3","wire","transaction_type",Operator.EQ,"WIRE_TRANSFER",Severity.LOW),
            new Rule("R4","currency","currency",Operator.NEQ,"USD",Severity.LOW));
        assertEquals(List.of("R2","R3"), evaluator.evaluate(t, rules).stream().map(Breach::ruleId).toList());
    }
    @Test void timestampHourIsEvaluatedInUtc() {
        var t = tx("1", "2024-01-15T01:00:00+02:00", "US");
        var rule = new Rule("R1","after","timestamp.hour",Operator.EQ,"23",Severity.LOW);
        assertEquals(1, evaluator.evaluate(t, List.of(rule)).size());
    }
    @Test void emptyBreachListIsValid() {
        var t = tx("1", "2024-01-15T10:00:00Z", "US");
        assertTrue(evaluator.evaluate(t, List.of()).isEmpty());
    }
}
