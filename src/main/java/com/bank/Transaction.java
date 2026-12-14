package com.bank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public record Transaction(
        LocalDateTime date,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceAfter) {

    public Transaction {
        Objects.requireNonNull(date, "date must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(balanceAfter, "balanceAfter must not be null");
    }
}
