package com.corebanking.api.dto;

import com.corebanking.api.entity.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAccountStatusRequest(
        @NotNull(message = "Status is required")
        AccountStatus status
) {
}