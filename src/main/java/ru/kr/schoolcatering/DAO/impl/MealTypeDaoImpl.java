package ru.kr.schoolcatering.DAO.impl;

import ru.kr.schoolcatering.DAO.MealTypeDao;
import ru.kr.schoolcatering.model.MealType;
import ru.kr.schoolcatering.tools.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class MealTypeDaoImpl implements MealTypeDao {

    @Override
    public Long insert(MealType mealType) throws SQLException {
        String sql = "INSERT INTO meal_types (type_name) VALUES (?) RETURNING meal_type_id";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, mealType.getTypeName());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("meal_type_id");
                }
            }
        }
        return null;
    }

    @Override
    public void update(MealType mealType) throws SQLException {
        String sql = "UPDATE meal_types SET type_name = ? WHERE meal_type_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, mealType.getTypeName());
            stmt.setLong(2, mealType.getMealTypeId());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Long mealTypeId) throws SQLException {
        String sql = "DELETE FROM meal_types WHERE meal_type_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, mealTypeId);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<MealType> findById(Long mealTypeId) throws SQLException {
        String sql = "SELECT meal_type_id, type_name, created_at, updated_at FROM meal_types WHERE meal_type_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, mealTypeId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toMealType(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<MealType> findByTypeName(String typeName) throws SQLException {
        String sql = "SELECT meal_type_id, type_name, created_at, updated_at FROM meal_types WHERE type_name = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, typeName);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toMealType(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<MealType> findAll() throws SQLException {
        String sql = "SELECT meal_type_id, type_name, created_at, updated_at FROM meal_types ORDER BY meal_type_id";

        List<MealType> mealTypes = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                mealTypes.add(toMealType(rs));
            }
        }
        return mealTypes;
    }


    private MealType toMealType(ResultSet rs) throws SQLException {
        MealType mealType = new MealType();
        mealType.setMealTypeId(rs.getLong("meal_type_id"));
        mealType.setTypeName(rs.getString("type_name"));
        mealType.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        mealType.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return mealType;
    }
}