package ru.kr.schoolcatering.DAO;

import ru.kr.schoolcatering.model.Supplier;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface SupplierDao {
    Long insert(Supplier supplier) throws SQLException;
    void update(Supplier supplier) throws SQLException;
    void delete(Long supplierId) throws SQLException;
    Optional<Supplier> findById(Long supplierId) throws SQLException;
    List<Supplier> findAll() throws SQLException;
}
