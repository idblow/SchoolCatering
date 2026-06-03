package ru.kr.schoolcatering.DAO;

import ru.kr.schoolcatering.model.Dish;

import java.sql.SQLException;
import java.util.Optional;
import java.util.List;

public interface DishDao {
    Long insert(Dish dish) throws SQLException;
    void update(Dish dish) throws SQLException;
    void delete(Long dishId) throws SQLException;
    Optional<Dish> findById(Long dishId) throws SQLException;
    List<Dish> findAll() throws SQLException;
    Optional<Dish> findByExactName(String name) throws SQLException;
}
