package ru.kr.schoolcatering.DAO.impl;

import ru.kr.schoolcatering.DAO.StaffDao;
import ru.kr.schoolcatering.model.Staff;
import ru.kr.schoolcatering.tools.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class StaffDaoImpl implements StaffDao {

    @Override
    public Long insert(Staff staff) throws SQLException {
        String sql = "INSERT INTO staff (last_name, first_name, patronymic, post, login, password_hash, role_) VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING staff_id";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, staff.getLastName());
            stmt.setString(2, staff.getFirstName());
            stmt.setString(3, staff.getPatronymic());
            stmt.setString(4, staff.getPost());
            stmt.setString(5, staff.getLogin());
            stmt.setString(6, staff.getPasswordHash());
            stmt.setString(7, staff.getRole());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("staff_id");
                }
            }
        }
        return null;
    }

    @Override
    public void update(Staff staff) throws SQLException {
        String sql = "UPDATE staff SET last_name = ?, first_name = ?, patronymic = ?, post = ?, login = ?, password_hash = ?, role_ = ? WHERE staff_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, staff.getLastName());
            stmt.setString(2, staff.getFirstName());
            stmt.setString(3, staff.getPatronymic());
            stmt.setString(4, staff.getPost());
            stmt.setString(5, staff.getLogin());
            stmt.setString(6, staff.getPasswordHash());
            stmt.setString(7, staff.getRole());
            stmt.setLong(8, staff.getStaffId());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Long staffId) throws SQLException {
        String sql = "DELETE FROM staff WHERE staff_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, staffId);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Staff> findById(Long staffId) throws SQLException {
        String sql = "SELECT staff_id, last_name, first_name, patronymic, post, login, password_hash, role_, created_at, updated_at FROM staff WHERE staff_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, staffId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toStaff(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Staff> findByLogin(String login) throws SQLException {
        String sql = "SELECT staff_id, last_name, first_name, patronymic, post, login, password_hash, role_, created_at, updated_at FROM staff WHERE login = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, login);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toStaff(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Staff> findAll() throws SQLException {
        String sql = "SELECT staff_id, last_name, first_name, patronymic, post, login, password_hash, role_, created_at, updated_at FROM staff ORDER BY last_name, first_name";

        List<Staff> staffList = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                staffList.add(toStaff(rs));
            }
        }
        return staffList;
    }


    @Override
    public Optional<Staff> findByLoginAndPassword(String login, String passwordHash) throws SQLException {
        String sql = "SELECT staff_id, last_name, first_name, patronymic, post, login, password_hash, role_, created_at, updated_at FROM staff " +
                "WHERE login = ? AND password_hash = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, login);
            stmt.setString(2, passwordHash);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toStaff(rs));
                }
            }
        }
        return Optional.empty();
    }

    private Staff toStaff(ResultSet rs) throws SQLException {
        Staff staff = new Staff();
        staff.setStaffId(rs.getLong("staff_id"));
        staff.setLastName(rs.getString("last_name"));
        staff.setFirstName(rs.getString("first_name"));
        staff.setPatronymic(rs.getString("patronymic"));
        staff.setPost(rs.getString("post"));
        staff.setLogin(rs.getString("login"));
        staff.setPasswordHash(rs.getString("password_hash"));
        staff.setRole(rs.getString("role_"));
        staff.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        staff.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return staff;
    }
}