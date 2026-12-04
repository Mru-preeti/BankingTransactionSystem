package com.banking.transactions.account.dto;

import com.banking.transactions.account.AccountType;

import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(
        @NotNull Long customerId,
        @NotNull AccountType accountType) {
}
