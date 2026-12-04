package com.banking.transactions.customer.dto;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long customerId,
        String fullName,
        String email,
        String phoneNumber,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
