package ru.kr.schoolcatering.DAO.impl;

import ru.kr.schoolcatering.DAO.TransactionDao;
import ru.kr.schoolcatering.model.Transaction;
import ru.kr.schoolcatering.tools.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class TransactionDaoImpl implements TransactionDao {

    @Override
    public Long insert(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (student_id, dish_id, sale_date, sale_time, total_summ, payment_method) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING transaction_id";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, transaction.getStudentId());
            stmt.setLong(2, transaction.getDishId());
            stmt.setDate(3, Date.valueOf(transaction.getSaleDate()));
            stmt.setTime(4, Time.valueOf(transaction.getSaleTime()));
            stmt.setDouble(5, transaction.getTotalSumm());
            stmt.setString(6, transaction.getPaymentMethod());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("transaction_id");
                }
            }
        }
        return null;
    }

    @Override
    public Optional<Transaction> findById(Long transactionId) throws SQLException {
        String sql = "SELECT transaction_id, student_id, dish_id, sale_date, sale_time, total_summ, payment_method, created_at FROM transactions WHERE transaction_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, transactionId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toTransaction(rs));
                }
            }
        }
        return Optional.empty();
    }


    @Override
    public List<Transaction> findAll() throws SQLException {
        String sql = "SELECT transaction_id, student_id, dish_id, sale_date, sale_time, total_summ, payment_method, created_at FROM transactions ORDER BY sale_date DESC, sale_time DESC";

        List<Transaction> transactions = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                transactions.add(toTransaction(rs));
            }
        }
        return transactions;
    }


    @Override
    public List<Transaction> findByDate(LocalDate date) throws SQLException {
        String sql = "SELECT transaction_id, student_id, dish_id, sale_date, sale_time, total_summ, payment_method, created_at FROM transactions " +
                "WHERE sale_date = ? ORDER BY sale_time";

        List<Transaction> transactions = new ArrayList<>();

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(date));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(toTransaction(rs));
                }
            }
        }
        return transactions;
    }



    @Override
    public Double getTotalRevenueByDate(LocalDate date) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_summ), 0) as total FROM transactions WHERE sale_date = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(date));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0.0;
    }


    private Transaction toTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getLong("transaction_id"));
        transaction.setStudentId(rs.getLong("student_id"));
        transaction.setDishId(rs.getLong("dish_id"));
        transaction.setSaleDate(rs.getDate("sale_date").toLocalDate());
        transaction.setSaleTime(rs.getTime("sale_time").toLocalTime());
        transaction.setTotalSumm(rs.getDouble("total_summ"));
        transaction.setPaymentMethod(rs.getString("payment_method"));
        transaction.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return transaction;
    }
}