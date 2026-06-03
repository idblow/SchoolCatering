package ru.kr.schoolcatering.DAO.impl;

import ru.kr.schoolcatering.DAO.DishDao;
import ru.kr.schoolcatering.model.Dish;
import ru.kr.schoolcatering.tools.DBConnection;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;


public class DishDaoImpl implements DishDao {

    private Properties prop = new Properties();
    public DishDaoImpl() {
        try (InputStream input = getClass().getResourceAsStream("/ru/kr/schoolcatering/sql.properties")) {
            prop.load(input);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long insert(Dish dish) throws SQLException {
        String sql = "INSERT INTO dishes (name_dish, weight, calories, protein, fat, carbs, price) VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING dish_id";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, dish.getNameDish());
            stmt.setObject(2, dish.getWeight());
            stmt.setObject(3, dish.getCalories());
            stmt.setDouble(4, dish.getProtein());
            stmt.setDouble(5, dish.getFat());
            stmt.setDouble(6, dish.getCarbs());
            stmt.setDouble(7, dish.getPrice());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("dish_id");
                }
            }
        }
        return null;
    }

    @Override
    public void update(Dish dish) throws SQLException {
        String sql = "UPDATE dishes SET name_dish = ?, weight = ?, calories = ?, protein = ?, fat = ?, carbs = ?, price = ? WHERE dish_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, dish.getNameDish());
            stmt.setObject(2, dish.getWeight());
            stmt.setObject(3, dish.getCalories());
            stmt.setDouble(4, dish.getProtein());
            stmt.setDouble(5, dish.getFat());
            stmt.setDouble(6, dish.getCarbs());
            stmt.setDouble(7, dish.getPrice());
            stmt.setLong(8, dish.getDishId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Long dishId) throws SQLException {
        String sql = "DELETE FROM dishes WHERE dish_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, dishId);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Dish> findById(Long dishId) throws SQLException {
        String sql = "SELECT dish_id, name_dish, weight, calories, protein, fat, carbs, price, created_at, updated_at FROM dishes WHERE dish_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, dishId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toDish(rs));
                }
            }
        }
        return Optional.empty();
    }



    @Override
    public List<Dish> findAll() throws SQLException {
        String sql = "SELECT dish_id, name_dish, weight, calories, protein, fat, carbs, price, created_at, updated_at FROM dishes ORDER BY name_dish";

        List<Dish> dishes = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                dishes.add(toDish(rs));
            }
        }
        return dishes;
    }


    @Override
    public Optional<Dish> findByExactName(String name) throws SQLException {
        String sql = "SELECT dish_id, name_dish, weight, calories, protein, fat, carbs, price, created_at, updated_at FROM dishes WHERE name_dish = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, name);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toDish(rs));
                }
            }
        }
        return Optional.empty();
    }


    private Dish toDish(ResultSet rs) throws SQLException {
        Dish dish = new Dish();
        dish.setDishId(rs.getLong("dish_id"));
        dish.setNameDish(rs.getString("name_dish"));

        int weight = rs.getInt("weight");
        if (!rs.wasNull()) {
            dish.setWeight(weight);
        }

        int calories = rs.getInt("calories");
        if (!rs.wasNull()) {
            dish.setCalories(calories);
        }

        dish.setProtein(rs.getDouble("protein"));
        dish.setFat(rs.getDouble("fat"));
        dish.setCarbs(rs.getDouble("carbs"));
        dish.setPrice(rs.getDouble("price"));
        dish.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        dish.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return dish;
    }
}