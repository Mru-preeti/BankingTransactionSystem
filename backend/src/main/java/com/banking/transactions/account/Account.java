package com.banking.transactions.account;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.banking.transactions.customer.Customer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "accounts",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_accounts_number",
                columnNames = "account_number"))
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id", columnDefinition = "BIGINT UNSIGNED", nullable = false)
    private Long accountId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "customer_id",
            columnDefinition = "BIGINT UNSIGNED",
            nullable = false)
    private Customer customer;

    @Column(name = "account_number", length = 34, nullable = false)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", length = 16, nullable = false)
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 16, nullable = false)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Column(name = "currency_code", length = 3, nullable = false)
    private String currencyCode = "INR";

    @Column(
            name = "balance",
            columnDefinition = "DECIMAL(19,2)",
            precision = 19,
            scale = 2,
            nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(
            name = "created_at",
            columnDefinition = "DATETIME(6)",
            nullable = false,
            insertable = false,
            updatable = false)
    private LocalDateTime createdAt;

    @Column(
            name = "updated_at",
            columnDefinition = "DATETIME(6)",
            nullable = false,
            insertable = false,
            updatable = false)
    private LocalDateTime updatedAt;

    protected Account() {
    }

    public Account(Customer customer, String accountNumber, AccountType accountType) {
        this.customer = customer;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
    }

    public Long getAccountId() {
        return accountId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Long getCustomerId() {
        return customer.getCustomerId();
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
