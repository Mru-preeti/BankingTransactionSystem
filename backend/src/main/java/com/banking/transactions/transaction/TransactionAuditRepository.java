package com.banking.transactions.transaction;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class TransactionAuditRepository {

    private static final String AUDIT_COLUMNS =
            "audit_id, transaction_id, account_id, event_type, previous_status, new_status, "
                    + "balance_before, balance_after, details, created_at";

    private static final RowMapper<TransactionAudit> AUDIT_ROW_MAPPER =
            (resultSet, rowNumber) -> new TransactionAudit(
                    resultSet.getLong("audit_id"),
                    resultSet.getLong("transaction_id"),
                    nullableLong(resultSet, "account_id"),
                    resultSet.getString("event_type"),
                    transactionStatus(resultSet.getString("previous_status")),
                    transactionStatus(resultSet.getString("new_status")),
                    resultSet.getBigDecimal("balance_before"),
                    resultSet.getBigDecimal("balance_after"),
                    resultSet.getString("details"),
                    resultSet.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbcTemplate;

    public TransactionAuditRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<TransactionAudit> findAllByTransactionIdOrderByCreatedAtAsc(Long transactionId) {
        return jdbcTemplate.query(
                "SELECT " + AUDIT_COLUMNS
                        + " FROM transaction_audit WHERE transaction_id = ? "
                        + "ORDER BY created_at ASC, audit_id ASC",
                AUDIT_ROW_MAPPER,
                transactionId);
    }

    public TransactionAudit insert(TransactionAudit audit) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO transaction_audit "
                            + "(transaction_id, account_id, event_type, previous_status, "
                            + "new_status, balance_before, balance_after, details) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, audit.getTransactionId());
            if (audit.getAccountId() == null) {
                statement.setNull(2, Types.BIGINT);
            } else {
                statement.setLong(2, audit.getAccountId());
            }
            statement.setString(3, audit.getEventType());
            setStatus(statement, 4, audit.getPreviousStatus());
            setStatus(statement, 5, audit.getNewStatus());
            statement.setBigDecimal(6, audit.getBalanceBefore());
            statement.setBigDecimal(7, audit.getBalanceAfter());
            statement.setString(8, audit.getDetails());
            return statement;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new DataRetrievalFailureException("Audit insert did not return an ID");
        }
        return jdbcTemplate.queryForObject(
                "SELECT " + AUDIT_COLUMNS + " FROM transaction_audit WHERE audit_id = ?",
                AUDIT_ROW_MAPPER,
                generatedId.longValue());
    }

    private static Long nullableLong(java.sql.ResultSet resultSet, String column)
            throws java.sql.SQLException {
        long value = resultSet.getLong(column);
        return resultSet.wasNull() ? null : value;
    }

    private static TransactionStatus transactionStatus(String value) {
        return value == null ? null : TransactionStatus.valueOf(value);
    }

    private static void setStatus(
            PreparedStatement statement,
            int parameterIndex,
            TransactionStatus status) throws java.sql.SQLException {
        if (status == null) {
            statement.setNull(parameterIndex, Types.VARCHAR);
        } else {
            statement.setString(parameterIndex, status.name());
        }
    }
}
