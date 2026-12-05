package com.banking.transactions.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BankTransaction {

    private Long transactionId;
    private String transactionRef;
    private TransactionType transactionType;
    private TransactionStatus status;
    private Long fromAccountId;
    private Long toAccountId;
    private String fromAccountRef;
    private String toAccountRef;
    private BigDecimal amount;
    private String currencyCode;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public BankTransaction(
            String transactionRef,
            TransactionType transactionType,
            TransactionStatus status,
            Long fromAccountId,
            Long toAccountId,
            String fromAccountRef,
            String toAccountRef,
            BigDecimal amount,
            String currencyCode,
            LocalDateTime completedAt) {
        this(null, transactionRef, transactionType, status, fromAccountId, toAccountId,
                fromAccountRef, toAccountRef, amount, currencyCode, null, completedAt);
    }

    public BankTransaction(
            Long transactionId,
            String transactionRef,
            TransactionType transactionType,
            TransactionStatus status,
            Long fromAccountId,
            Long toAccountId,
            String fromAccountRef,
            String toAccountRef,
            BigDecimal amount,
            String currencyCode,
            LocalDateTime createdAt,
            LocalDateTime completedAt) {
        this.transactionId = transactionId;
        this.transactionRef = transactionRef;
        this.transactionType = transactionType;
        this.status = status;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.fromAccountRef = fromAccountRef;
        this.toAccountRef = toAccountRef;
        this.amount = amount;
        this.currencyCode = currencyCode;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public String getFromAccountRef() {
        return fromAccountRef;
    }

    public String getToAccountRef() {
        return toAccountRef;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
