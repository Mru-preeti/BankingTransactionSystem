package com.banking.transactions.transaction;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Optional;

import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class FailedTransactionRepository {

    private static final String FAILURE_COLUMNS =
            "failure_id, transaction_id, failure_code, failure_reason, failed_at";

    private static final RowMapper<FailedTransaction> FAILURE_ROW_MAPPER =
            (resultSet, rowNumber) -> new FailedTransaction(
                    resultSet.getLong("failure_id"),
                    resultSet.getLong("transaction_id"),
                    resultSet.getString("failure_code"),
                    resultSet.getString("failure_reason"),
                    resultSet.getTimestamp("failed_at").toLocalDateTime());

    private final JdbcTemplate jdbcTemplate;

    public FailedTransactionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<FailedTransaction> findByTransactionId(Long transactionId) {
        return jdbcTemplate.query(
                        "SELECT " + FAILURE_COLUMNS
                                + " FROM failed_transactions WHERE transaction_id = ?",
                        FAILURE_ROW_MAPPER,
                        transactionId)
                .stream()
                .findFirst();
    }

    public FailedTransaction insert(FailedTransaction failure) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO failed_transactions "
                            + "(transaction_id, failure_code, failure_reason) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, failure.getTransactionId());
            statement.setString(2, failure.getFailureCode());
            statement.setString(3, failure.getFailureReason());
            return statement;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new DataRetrievalFailureException("Failure insert did not return an ID");
        }
        return jdbcTemplate.queryForObject(
                "SELECT " + FAILURE_COLUMNS + " FROM failed_transactions WHERE failure_id = ?",
                FAILURE_ROW_MAPPER,
                generatedId.longValue());
    }
}
