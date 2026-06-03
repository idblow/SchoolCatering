package ru.kr.schoolcatering.DAO.impl;

import ru.kr.schoolcatering.DAO.SupplierDao;
import ru.kr.schoolcatering.model.Supplier;
import ru.kr.schoolcatering.tools.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class SupplierDaoImpl implements SupplierDao {

    @Override
    public Long insert(Supplier supplier) throws SQLException {
        String sql = "INSERT INTO suppliers (name_, contact_person, phone, inn) VALUES (?, ?, ?, ?) RETURNING supplier_id";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, supplier.getName());
            stmt.setString(2, supplier.getContactPerson());
            stmt.setString(3, supplier.getPhone());
            stmt.setString(4, supplier.getInn());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("supplier_id");
                }
            }
        }
        return null;
    }

    @Override
    public void update(Supplier supplier) throws SQLException {
        String sql = "UPDATE suppliers SET name_ = ?, contact_person = ?, phone = ?, inn = ? WHERE supplier_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, supplier.getName());
            stmt.setString(2, supplier.getContactPerson());
            stmt.setString(3, supplier.getPhone());
            stmt.setString(4, supplier.getInn());
            stmt.setLong(5, supplier.getSupplierId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Long supplierId) throws SQLException {
        String sql = "DELETE FROM suppliers WHERE supplier_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, supplierId);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Supplier> findById(Long supplierId) throws SQLException {
        String sql = "SELECT supplier_id, name_, contact_person, phone, inn, created_at, updated_at FROM suppliers WHERE supplier_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, supplierId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toSupplier(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Supplier> findAll() throws SQLException {
        String sql = "SELECT supplier_id, name_, contact_person, phone, inn, created_at, updated_at FROM suppliers ORDER BY name_";

        List<Supplier> suppliers = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                suppliers.add(toSupplier(rs));
            }
        }
        return suppliers;
    }

    private Supplier toSupplier(ResultSet rs) throws SQLException {
        Supplier supplier = new Supplier();
        supplier.setSupplierId(rs.getLong("supplier_id"));
        supplier.setName(rs.getString("name_"));
        supplier.setContactPerson(rs.getString("contact_person"));
        supplier.setPhone(rs.getString("phone"));
        supplier.setInn(rs.getString("inn"));
        supplier.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        supplier.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return supplier;
    }
}
