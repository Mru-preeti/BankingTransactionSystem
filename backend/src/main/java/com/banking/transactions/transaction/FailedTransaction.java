package com.banking.transactions.transaction;

import java.time.LocalDateTime;

public class FailedTransaction {

    private Long failureId;
    private Long transactionId;
    private String failureCode;
    private String failureReason;
    private LocalDateTime failedAt;

    public FailedTransaction(Long transactionId, String failureCode, String failureReason) {
        this(null, transactionId, failureCode, failureReason, null);
    }

    public FailedTransaction(
            Long failureId,
            Long transactionId,
            String failureCode,
            String failureReason,
            LocalDateTime failedAt) {
        this.failureId = failureId;
        this.transactionId = transactionId;
        this.failureCode = failureCode;
        this.failureReason = failureReason;
        this.failedAt = failedAt;
    }

    public Long getFailureId() {
        return failureId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public String getFailureCode() {
        return failureCode;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getFailedAt() {
        return failedAt;
    }
}
