package ru.kr.schoolcatering.DAO;

import ru.kr.schoolcatering.model.Staff;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface StaffDao {
    Long insert(Staff staff) throws SQLException;
    void update(Staff staff) throws SQLException;
    void delete(Long staffId) throws SQLException;
    Optional<Staff> findById(Long staffId) throws SQLException;
    Optional<Staff> findByLogin(String login) throws SQLException;
    List<Staff> findAll() throws SQLException;
    Optional<Staff> findByLoginAndPassword(String login, String passwordHash) throws SQLException;
}
