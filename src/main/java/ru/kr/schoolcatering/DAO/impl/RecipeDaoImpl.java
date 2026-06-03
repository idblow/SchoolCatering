package ru.kr.schoolcatering.DAO.impl;

import ru.kr.schoolcatering.DAO.RecipeDao;
import ru.kr.schoolcatering.model.Recipe;
import ru.kr.schoolcatering.tools.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class RecipeDaoImpl implements RecipeDao {

    @Override
    public Long insert(Recipe recipe) throws SQLException {
        String sql = "INSERT INTO recipes (dish_id, product_id, quantity_per_portion) VALUES (?, ?, ?) RETURNING recipe_id";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, recipe.getDishId());
            stmt.setLong(2, recipe.getProductId());
            stmt.setDouble(3, recipe.getQuantityPerPortion());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("recipe_id");
                }
            }
        }
        return null;
    }

    @Override
    public void update(Recipe recipe) throws SQLException {
        String sql = "UPDATE recipes SET dish_id = ?, product_id = ?, quantity_per_portion = ? WHERE recipe_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, recipe.getDishId());
            stmt.setLong(2, recipe.getProductId());
            stmt.setDouble(3, recipe.getQuantityPerPortion());
            stmt.setLong(4, recipe.getRecipeId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Long recipeId) throws SQLException {
        String sql = "DELETE FROM recipes WHERE recipe_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, recipeId);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Recipe> findById(Long recipeId) throws SQLException {
        String sql = "SELECT recipe_id, dish_id, product_id, quantity_per_portion, created_at, updated_at FROM recipes WHERE recipe_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, recipeId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toRecipe(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Recipe> findAll() throws SQLException {
        String sql = "SELECT recipe_id, dish_id, product_id, quantity_per_portion, created_at, updated_at FROM recipes ORDER BY dish_id";

        List<Recipe> recipes = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                recipes.add(toRecipe(rs));
            }
        }
        return recipes;
    }


    private Recipe toRecipe(ResultSet rs) throws SQLException {
        Recipe recipe = new Recipe();
        recipe.setRecipeId(rs.getLong("recipe_id"));
        recipe.setDishId(rs.getLong("dish_id"));
        recipe.setProductId(rs.getLong("product_id"));
        recipe.setQuantityPerPortion(rs.getDouble("quantity_per_portion"));
        recipe.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        recipe.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return recipe;
    }

}