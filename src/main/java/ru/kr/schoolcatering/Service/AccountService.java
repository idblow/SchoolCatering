package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.AccountDao;
import ru.kr.schoolcatering.DAO.StudentDao;
import ru.kr.schoolcatering.DAO.impl.AccountDaoImpl;
import ru.kr.schoolcatering.DAO.impl.StudentDaoImpl;
import ru.kr.schoolcatering.model.Account;
import ru.kr.schoolcatering.model.Student;

import java.sql.SQLException;
import java.util.Optional;

public class AccountService {

    private final AccountDao accountDao;
    private final StudentDao studentDao;

    public AccountService() {
        this.accountDao = new AccountDaoImpl();
        this.studentDao = new StudentDaoImpl();
    }

    public Account createAccount(Long studentId) throws SQLException {
        Account account = new Account();
        account.setStudentId(studentId);
        account.setBalance(0.0);

        Long accountId = accountDao.insert(account);
        return accountDao.findById(accountId).orElseThrow();
    }

    public Double topUpBalance(Long studentId, Double sum) throws SQLException {
        if (sum == null || sum <= 0.0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть положительной");
        }
        Optional<Student> student = studentDao.findById(studentId);
        if (student.isEmpty()) {
            throw new IllegalArgumentException("Ученик с ID " + studentId + " не найден");
        }

        Optional<Account> account = accountDao.findByStudentId(studentId);
        if (account.isEmpty()) {
            createAccount(studentId);
        }
        return accountDao.topUpBalance(studentId, sum);
    }


    public Double getBalance(Long studentId) throws SQLException {
        Optional<Account> account = accountDao.findByStudentId(studentId);
        if (account.isPresent()) {
            return account.get().getBalance();
        } else {
            return 0.0;
        }
    }

}