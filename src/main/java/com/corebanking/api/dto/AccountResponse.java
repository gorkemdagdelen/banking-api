package com.corebanking.api.dto;

import com.corebanking.api.entity.Account;
import com.corebanking.api.entity.AccountStatus;
import com.corebanking.api.entity.Currency;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        Long id,
        Long customerId,
        String iban,
        Currency currency,
        BigDecimal balance,
        AccountStatus status,
        Instant createdAt
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getCustomer().getId(),
                account.getIban(),
                account.getCurrency(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }
}