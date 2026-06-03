package ru.kr.schoolcatering.DAO;

import ru.kr.schoolcatering.model.MealType;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface MealTypeDao {
    Long insert(MealType mealType) throws SQLException;
    void update(MealType mealType) throws SQLException;
    void delete(Long mealTypeId) throws SQLException;
    Optional<MealType> findById(Long mealTypeId) throws SQLException;
    Optional<MealType> findByTypeName(String typeName) throws SQLException;
    List<MealType> findAll() throws SQLException;
}
