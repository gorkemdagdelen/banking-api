package com.corebanking.api.dto;

import com.corebanking.api.repository.TransactionSummaryProjection;

import java.math.BigDecimal;

public record TransactionSummaryResponse(
        Long customerId,
        String fullName,
        String currency,
        String transactionType,
        Long transactionCount,
        BigDecimal totalAmount
) {
    public static TransactionSummaryResponse from(TransactionSummaryProjection projection) {
        return new TransactionSummaryResponse(
                projection.getCustomerId(),
                projection.getFullName(),
                projection.getCurrency(),
                projection.getTransactionType(),
                projection.getTransactionCount(),
                projection.getTotalAmount()
        );
    }
}