package ru.kr.schoolcatering.DAO;

import ru.kr.schoolcatering.model.Recipe;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;


public interface RecipeDao {
    Long insert(Recipe recipe) throws SQLException;
    void update(Recipe recipe) throws SQLException;
    void delete(Long recipeId) throws SQLException;
    Optional<Recipe> findById(Long recipeId) throws SQLException;
    List<Recipe> findAll() throws SQLException;
}