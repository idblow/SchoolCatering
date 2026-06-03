package ru.kr.schoolcatering.DAO;
import ru.kr.schoolcatering.model.Menu;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MenuDao {
    Long insert(Menu menu) throws SQLException;
    void update(Menu menu) throws SQLException;
    void delete(Long menuId) throws SQLException;
    Optional<Menu> findById(Long menuId) throws SQLException;
    List<Menu> findAll() throws SQLException;
    List<Menu> findByDateAndMealType(LocalDate date, Long mealTypeId) throws SQLException;

}