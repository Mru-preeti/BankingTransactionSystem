package com.banking.transactions.account.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.banking.transactions.account.AccountStatus;
import com.banking.transactions.account.AccountType;

public record AccountResponse(
        Long accountId,
        Long customerId,
        String accountNumber,
        AccountType accountType,
        AccountStatus status,
        String currencyCode,
        BigDecimal balance,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
