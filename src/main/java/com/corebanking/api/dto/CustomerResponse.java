package com.corebanking.api.dto;

import com.corebanking.api.entity.Customer;

import java.time.Instant;

public record CustomerResponse(
        Long id,
        String nationalId,
        String fullName,
        String email,
        Instant createdAt
) {
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getNationalId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getCreatedAt()
        );
    }
}