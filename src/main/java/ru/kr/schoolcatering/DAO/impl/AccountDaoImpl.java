package ru.kr.schoolcatering.DAO.impl;

import lombok.Getter;
import ru.kr.schoolcatering.DAO.AccountDao;
import ru.kr.schoolcatering.model.Account;
import ru.kr.schoolcatering.tools.DBConnection;

import java.sql.*;
import java.util.Optional;


public class AccountDaoImpl implements AccountDao {

    @Override
    public Long insert(Account account) throws SQLException {
        String sql = "INSERT INTO accounts (student_id, balance) VALUES (?, ?) RETURNING account_id";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, account.getStudentId());
            stmt.setDouble(2, account.getBalance());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("account_id");
                }
            }
        }
        return null;
    }

    @Override
    public void update(Account account) throws SQLException {
        String sql = "UPDATE accounts SET balance = ?, last_updated = CURRENT_TIMESTAMP WHERE account_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setDouble(1, account.getBalance());
            stmt.setLong(2, account.getAccountId());
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Account> findByStudentId(Long studentId) throws SQLException {
        String sql = "SELECT account_id, student_id, balance, last_updated, created_at FROM accounts WHERE student_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toAccount(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Account> findById(Long accountId) throws SQLException {
        String sql = "SELECT account_id, student_id, balance, last_updated, created_at FROM accounts WHERE account_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toAccount(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Double topUpBalance(Long studentId, Double sum) throws SQLException {
        String sql = "UPDATE accounts SET balance = balance + ?, last_updated = CURRENT_TIMESTAMP WHERE student_id = ? RETURNING balance";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setDouble(1, sum);
            stmt.setLong(2, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance");
                }
            }
        }
        return 0.0;
    }


    @Override
    public boolean hasMoney(Long studentId, Double sum) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE student_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Double balance = rs.getDouble("balance");
                    return balance.compareTo(sum) >= 0;
                }
            }
        }
        return false;
    }


    private Account toAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getLong("account_id"));
        account.setStudentId(rs.getLong("student_id"));
        account.setBalance(rs.getDouble("balance"));
        account.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return account;
    }
}