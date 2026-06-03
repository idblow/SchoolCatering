package ru.kr.schoolcatering.DAO;

import ru.kr.schoolcatering.model.Account;

import java.sql.SQLException;
import java.util.Optional;

public interface AccountDao {
    Long insert(Account account) throws SQLException;
    void update(Account account) throws SQLException;
    Optional<Account> findByStudentId(Long studentId) throws SQLException;
    Optional<Account> findById(Long accountId) throws SQLException;
    Double topUpBalance(Long studentId, Double sum) throws SQLException;
    boolean hasMoney(Long studentId, Double sum) throws SQLException;
}
