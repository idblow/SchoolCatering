package ru.kr.schoolcatering.DAO;

import ru.kr.schoolcatering.model.Grade;

import java.sql.SQLException;
import java.util.Optional;
import java.util.List;

public interface GradeDao {
    Long insert(Grade grade) throws SQLException;
    void update(Grade grade) throws SQLException;
    void delete(Long gradeId) throws SQLException;
    Optional<Grade> findById(Long gradeId) throws SQLException;
    List<Grade> findAll() throws SQLException;
}
