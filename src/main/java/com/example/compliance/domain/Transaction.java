package com.example.compliance.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

public record Transaction(String transactionId, OffsetDateTime timestamp, BigDecimal amount,
                          String currency, String country, String customerId,
                          String accountType, String transactionType) {
    public Transaction {
        transactionId = required(transactionId, "transaction_id");
        Objects.requireNonNull(timestamp, "timestamp is required");
        Objects.requireNonNull(amount, "amount is required");
        if (amount.signum() < 0) throw new IllegalArgumentException("amount cannot be negative");
        currency = required(currency, "currency");
        country = required(country, "country");
        customerId = required(customerId, "customer_id");
        accountType = required(accountType, "account_type");
        transactionType = required(transactionType, "transaction_type");
    }
    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
        return value;
    }
    public int utcHour() { return timestamp.withOffsetSameInstant(ZoneOffset.UTC).getHour(); }
}
