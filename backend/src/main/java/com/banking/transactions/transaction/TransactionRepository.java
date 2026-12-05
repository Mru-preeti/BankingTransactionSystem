package com.banking.transactions.transaction;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class TransactionRepository {

    private static final String TRANSACTION_COLUMNS =
            "transaction_id, transaction_ref, transaction_type, status, "
                    + "from_account_id, to_account_id, from_account_ref, to_account_ref, "
                    + "amount, currency_code, created_at, completed_at";

    private static final RowMapper<BankTransaction> TRANSACTION_ROW_MAPPER =
            (resultSet, rowNumber) -> new BankTransaction(
                    resultSet.getLong("transaction_id"),
                    resultSet.getString("transaction_ref"),
                    TransactionType.valueOf(resultSet.getString("transaction_type")),
                    TransactionStatus.valueOf(resultSet.getString("status")),
                    nullableLong(resultSet, "from_account_id"),
                    nullableLong(resultSet, "to_account_id"),
                    resultSet.getString("from_account_ref"),
                    resultSet.getString("to_account_ref"),
                    resultSet.getBigDecimal("amount"),
                    resultSet.getString("currency_code"),
                    toLocalDateTime(resultSet.getTimestamp("created_at")),
                    toLocalDateTime(resultSet.getTimestamp("completed_at")));

    private final JdbcTemplate jdbcTemplate;

    public TransactionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<BankTransaction> findById(Long transactionId) {
        return jdbcTemplate.query(
                        "SELECT " + TRANSACTION_COLUMNS
                                + " FROM transactions WHERE transaction_id = ?",
                        TRANSACTION_ROW_MAPPER,
                        transactionId)
                .stream()
                .findFirst();
    }

    public Optional<BankTransaction> findByTransactionRef(String transactionRef) {
        return jdbcTemplate.query(
                        "SELECT " + TRANSACTION_COLUMNS
                                + " FROM transactions WHERE transaction_ref = ?",
                        TRANSACTION_ROW_MAPPER,
                        transactionRef)
                .stream()
                .findFirst();
    }

    public BankTransaction insert(BankTransaction transaction) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO transactions "
                            + "(transaction_ref, transaction_type, status, from_account_id, "
                            + "to_account_id, from_account_ref, to_account_ref, amount, "
                            + "currency_code, completed_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, transaction.getTransactionRef());
            statement.setString(2, transaction.getTransactionType().name());
            statement.setString(3, transaction.getStatus().name());
            setNullableLong(statement, 4, transaction.getFromAccountId());
            setNullableLong(statement, 5, transaction.getToAccountId());
            statement.setString(6, transaction.getFromAccountRef());
            statement.setString(7, transaction.getToAccountRef());
            statement.setBigDecimal(8, transaction.getAmount());
            statement.setString(9, transaction.getCurrencyCode());
            if (transaction.getCompletedAt() == null) {
                statement.setNull(10, Types.TIMESTAMP);
            } else {
                statement.setTimestamp(10, java.sql.Timestamp.valueOf(transaction.getCompletedAt()));
            }
            return statement;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new DataRetrievalFailureException("Transaction insert did not return an ID");
        }
        return findById(generatedId.longValue())
                .orElseThrow(() -> new DataRetrievalFailureException(
                        "Inserted transaction could not be retrieved"));
    }

    public int updateStatus(
            Long transactionId,
            TransactionStatus status,
            LocalDateTime completedAt) {
        return jdbcTemplate.update(
                "UPDATE transactions SET status = ?, completed_at = ? WHERE transaction_id = ?",
                status.name(),
                completedAt == null ? null : java.sql.Timestamp.valueOf(completedAt),
                transactionId);
    }

    private static Long nullableLong(java.sql.ResultSet resultSet, String column)
            throws java.sql.SQLException {
        long value = resultSet.getLong(column);
        return resultSet.wasNull() ? null : value;
    }

    private static void setNullableLong(
            PreparedStatement statement,
            int parameterIndex,
            Long value) throws java.sql.SQLException {
        if (value == null) {
            statement.setNull(parameterIndex, Types.BIGINT);
        } else {
            statement.setLong(parameterIndex, value);
        }
    }

    private static LocalDateTime toLocalDateTime(java.sql.Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
