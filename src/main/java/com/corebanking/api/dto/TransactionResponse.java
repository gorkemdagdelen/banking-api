package com.corebanking.api.dto;

import com.corebanking.api.entity.Currency;
import com.corebanking.api.entity.Transaction;
import com.corebanking.api.entity.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        String referenceCode,
        Long sourceAccountId,
        Long targetAccountId,
        TransactionType transactionType,
        BigDecimal amount,
        Currency currency,
        String description,
        Instant createdAt
) {
    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getReferenceCode(),
                transaction.getSourceAccount() != null ? transaction.getSourceAccount().getId() : null,
                transaction.getTargetAccount() != null ? transaction.getTargetAccount().getId() : null,
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getDescription(),
                transaction.getCreatedAt()
        );
    }
}