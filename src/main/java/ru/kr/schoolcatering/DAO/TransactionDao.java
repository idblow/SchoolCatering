package ru.kr.schoolcatering.DAO;

import ru.kr.schoolcatering.model.Transaction;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionDao {
    Long insert(Transaction transaction) throws SQLException;
    Optional<Transaction> findById(Long transactionId) throws SQLException;
    List<Transaction> findAll() throws SQLException;
    List<Transaction> findByDate(LocalDate date) throws SQLException;
    Double getTotalRevenueByDate(LocalDate date) throws SQLException;
}
