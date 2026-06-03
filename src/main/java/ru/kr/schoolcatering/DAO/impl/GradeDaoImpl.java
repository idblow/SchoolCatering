package ru.kr.schoolcatering.DAO.impl;

import ru.kr.schoolcatering.DAO.GradeDao;
import ru.kr.schoolcatering.model.Grade;
import ru.kr.schoolcatering.tools.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GradeDaoImpl implements GradeDao {

    @Override
    public Long insert(Grade grade) throws SQLException {
        String sql = "INSERT INTO grades (grade_name) VALUES (?) RETURNING grade_id";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, grade.getGradeName());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("grade_id");
                }
            }
        }
        return null;
    }

    @Override
    public void update(Grade grade) throws SQLException {
        String sql = "UPDATE grades SET grade_name = ? WHERE grade_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, grade.getGradeName());
            stmt.setLong(2, grade.getGradeId());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Long gradeId) throws SQLException {
        String sql = "DELETE FROM grades WHERE grade_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, gradeId);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Grade> findById(Long gradeId) throws SQLException {
        String sql = "SELECT grade_id, grade_name, created_at, updated_at FROM grades WHERE grade_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, gradeId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toGrade(rs));
                }
            }
        }
        return Optional.empty();
    }


    @Override
    public List<Grade> findAll() throws SQLException {
        String sql = "SELECT grade_id, grade_name, created_at, updated_at FROM grades ORDER BY grade_name";

        List<Grade> grades = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                grades.add(toGrade(rs));
            }
        }
        return grades;
    }

    private Grade toGrade(ResultSet rs) throws SQLException {
        Grade grade = new Grade();
        grade.setGradeId(rs.getLong("grade_id"));
        grade.setGradeName(rs.getString("grade_name"));
        grade.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        grade.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return grade;
    }
}