package ru.kr.schoolcatering.DAO.impl;

import ru.kr.schoolcatering.DAO.StudentDao;
import ru.kr.schoolcatering.tools.DBConnection;
import ru.kr.schoolcatering.model.Student;

import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class StudentDaoImpl implements StudentDao {

    private final Properties sql = new Properties();

    public StudentDaoImpl() {
        try (InputStream input = getClass().getResourceAsStream("/ru/kr/schoolcatering/sql.properties")) {
            sql.load(input);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка загрузки sql.properties", e);
        }
    }

    @Override
    public Long insert(Student student) throws SQLException {
        String query = sql.getProperty("student.insert");

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(query)) {
            stmt.setString(1, student.getLastName());
            stmt.setString(2, student.getFirstName());
            stmt.setString(3, student.getPatronymic());
            stmt.setLong(4, student.getGradeId());
            stmt.setDate(5, Date.valueOf(student.getBirthDate()));
            stmt.setString(6, student.getDietaryRestrictions());  // ← 6 параметров

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("student_id");
                }
            }
        }
        return null;
    }

    @Override
    public void update(Student student) throws SQLException {
        String query = sql.getProperty("student.update");

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(query)) {
            stmt.setString(1, student.getLastName());
            stmt.setString(2, student.getFirstName());
            stmt.setString(3, student.getPatronymic());
            stmt.setLong(4, student.getGradeId());
            stmt.setDate(5, Date.valueOf(student.getBirthDate()));
            stmt.setString(6, student.getDietaryRestrictions());
            stmt.setLong(7, student.getStudentId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Long studentId) throws SQLException {
        String query = sql.getProperty("student.delete");

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(query)) {
            stmt.setLong(1, studentId);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Student> findById(Long studentId) throws SQLException {
        String query = sql.getProperty("student.find_by_id");

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(query)) {
            stmt.setLong(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toStudent(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Student> findAll() throws SQLException {
        String query = sql.getProperty("student.find_all");

        List<Student> students = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                students.add(toStudent(rs));
            }
        }
        return students;
    }

    @Override
    public List<Student> findByLastName(String lastName) throws SQLException {
        String query = sql.getProperty("student.find_by_lastname");

        List<Student> students = new ArrayList<>();

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(query)) {
            stmt.setString(1, "%" + lastName + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    students.add(toStudent(rs));
                }
            }
        }
        return students;
    }

    private Student toStudent(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setStudentId(rs.getLong("student_id"));
        student.setLastName(rs.getString("last_name"));
        student.setFirstName(rs.getString("first_name"));
        student.setPatronymic(rs.getString("patronymic"));
        student.setGradeId(rs.getLong("grade_id"));
        student.setBirthDate(rs.getDate("birth_date").toLocalDate());
        student.setDietaryRestrictions(rs.getString("dietary_restrictions"));
        student.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        student.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return student;
    }
}