package com.corebanking.api.repository;

import java.math.BigDecimal;

public interface TransactionSummaryProjection {

    Long getCustomerId();

    String getFullName();

    String getCurrency();

    String getTransactionType();

    Long getTransactionCount();

    BigDecimal getTotalAmount();
}