package ru.kr.schoolcatering.DAO;

import ru.kr.schoolcatering.model.Product;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ProductDao {
    Long insert(Product product) throws SQLException;
    void update(Product product) throws SQLException;
    void delete(Long productId) throws SQLException;
    Optional<Product> findById(Long productId) throws SQLException;
    List<Product> findByName(String name) throws SQLException;
    List<Product> findAll() throws SQLException;
}
