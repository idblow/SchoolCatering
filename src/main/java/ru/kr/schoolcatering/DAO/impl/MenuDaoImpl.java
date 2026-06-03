package ru.kr.schoolcatering.DAO.impl;

import ru.kr.schoolcatering.DAO.MenuDao;
import ru.kr.schoolcatering.model.Menu;
import ru.kr.schoolcatering.tools.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MenuDaoImpl implements MenuDao {

    @Override
    public Long insert(Menu menu) throws SQLException {
        String sql = "INSERT INTO menus (menu_date, meal_type_id, dish_id, staff_id, planned_quantity) VALUES (?, ?, ?, ?, ?) RETURNING menu_id";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(menu.getMenuDate()));
            stmt.setLong(2, menu.getMealTypeId());
            stmt.setLong(3, menu.getDishId());
            stmt.setLong(4, menu.getStaffId());
            stmt.setInt(5, menu.getPlannedQuantity());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("menu_id");
                }
            }
        }
        return null;
    }

    @Override
    public void update(Menu menu) throws SQLException {
        String sql = "UPDATE menus SET menu_date = ?, meal_type_id = ?, dish_id = ?, staff_id = ?, planned_quantity = ? WHERE menu_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(menu.getMenuDate()));
            stmt.setLong(2, menu.getMealTypeId());
            stmt.setLong(3, menu.getDishId());
            stmt.setLong(4, menu.getStaffId());
            stmt.setInt(5, menu.getPlannedQuantity());
            stmt.setLong(6, menu.getMenuId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Long menuId) throws SQLException {
        String sql = "DELETE FROM menus WHERE menu_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, menuId);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Menu> findById(Long menuId) throws SQLException {
        String sql = "SELECT menu_id, menu_date, meal_type_id, dish_id, staff_id, planned_quantity, created_at, updated_at FROM menus WHERE menu_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, menuId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toMenu(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Menu> findAll() throws SQLException {
        String sql = "SELECT menu_id, menu_date, meal_type_id, dish_id, staff_id, planned_quantity, created_at, updated_at FROM menus ORDER BY menu_date, meal_type_id";

        List<Menu> menus = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                menus.add(toMenu(rs));
            }
        }
        return menus;
    }
    @Override
    public List<Menu> findByDateAndMealType(LocalDate date, Long mealTypeId) throws SQLException {
        String sql = "SELECT menu_id, menu_date, meal_type_id, dish_id, staff_id, planned_quantity, created_at, updated_at " +
                "FROM menus WHERE menu_date = ? AND meal_type_id = ?";

        List<Menu> menus = new ArrayList<>();

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(date));
            stmt.setLong(2, mealTypeId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    menus.add(toMenu(rs));
                }
            }
        }
        return menus;
    }

    private Menu toMenu(ResultSet rs) throws SQLException {
        Menu menu = new Menu();
        menu.setMenuId(rs.getLong("menu_id"));
        menu.setMenuDate(rs.getDate("menu_date").toLocalDate());
        menu.setMealTypeId(rs.getLong("meal_type_id"));
        menu.setDishId(rs.getLong("dish_id"));
        menu.setStaffId(rs.getLong("staff_id"));
        menu.setPlannedQuantity(rs.getInt("planned_quantity"));
        menu.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        menu.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return menu;
    }
}