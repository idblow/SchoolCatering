package ru.kr.schoolcatering.DAO;

import ru.kr.schoolcatering.model.Student;

import java.sql.SQLException;
import java.util.Optional;
import java.util.List;

public interface StudentDao {
    Long insert(Student student) throws SQLException;
    void update(Student student) throws SQLException;
    void delete(Long studentId) throws SQLException;
    Optional<Student> findById(Long studentId) throws SQLException; //поиск по id
    List<Student> findAll() throws SQLException;
    List<Student> findByLastName(String lastName) throws SQLException;
}
