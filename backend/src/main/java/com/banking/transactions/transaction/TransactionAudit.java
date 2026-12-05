package com.banking.transactions.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionAudit {

    private Long auditId;
    private Long transactionId;
    private Long accountId;
    private String eventType;
    private TransactionStatus previousStatus;
    private TransactionStatus newStatus;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private String details;
    private LocalDateTime createdAt;

    public TransactionAudit(
            Long transactionId,
            Long accountId,
            String eventType,
            TransactionStatus previousStatus,
            TransactionStatus newStatus,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter,
            String details) {
        this(null, transactionId, accountId, eventType, previousStatus, newStatus,
                balanceBefore, balanceAfter, details, null);
    }

    public TransactionAudit(
            Long auditId,
            Long transactionId,
            Long accountId,
            String eventType,
            TransactionStatus previousStatus,
            TransactionStatus newStatus,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter,
            String details,
            LocalDateTime createdAt) {
        this.auditId = auditId;
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.eventType = eventType;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.details = details;
        this.createdAt = createdAt;
    }

    public Long getAuditId() {
        return auditId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public String getEventType() {
        return eventType;
    }

    public TransactionStatus getPreviousStatus() {
        return previousStatus;
    }

    public TransactionStatus getNewStatus() {
        return newStatus;
    }

    public BigDecimal getBalanceBefore() {
        return balanceBefore;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
