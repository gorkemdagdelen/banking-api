package com.corebanking.api.dto;

import com.corebanking.api.entity.Currency;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(
        @NotNull(message = "Customer ID is required")
        Long customerId,

        @NotNull(message = "Currency is required")
        Currency currency
) {
}