package com.banking.transactions.account;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Account {

    private Long accountId;
    private Long customerId;
    private String accountNumber;
    private AccountType accountType;
    private AccountStatus status;
    private String currencyCode;
    private BigDecimal balance;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Account(Long customerId, String accountNumber, AccountType accountType) {
        this(null, customerId, accountNumber, accountType, AccountStatus.ACTIVE, "INR",
                BigDecimal.ZERO, null, null);
    }

    public Account(
            Long accountId,
            Long customerId,
            String accountNumber,
            AccountType accountType,
            AccountStatus status,
            String currencyCode,
            BigDecimal balance,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.accountId = accountId;
        this.customerId = customerId;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.status = status;
        this.currencyCode = currencyCode;
        this.balance = balance;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getAccountId() {
        return accountId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void updateBalance(BigDecimal balance) {
        if (balance == null || balance.signum() < 0) {
            throw new IllegalArgumentException("Account balance must be non-negative");
        }
        this.balance = balance;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
