package ru.kr.schoolcatering.DAO.impl;

import ru.kr.schoolcatering.DAO.ProductDao;
import ru.kr.schoolcatering.model.Product;
import ru.kr.schoolcatering.tools.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class ProductDaoImpl implements ProductDao {

    @Override
    public Long insert(Product product) throws SQLException {
        String sql = "INSERT INTO products (name_product, unit_of_measure, supplier_id, current_stock) VALUES (?, ?, ?, ?) RETURNING product_id";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, product.getNameProduct());
            stmt.setString(2, product.getUnitOfMeasure());
            stmt.setObject(3, product.getSupplierId());
            stmt.setDouble(4, product.getCurrentStock());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("product_id");
                }
            }
        }
        return null;
    }

    @Override
    public void update(Product product) throws SQLException {
        String sql = "UPDATE products SET name_product = ?, unit_of_measure = ?, supplier_id = ?, current_stock = ? WHERE product_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, product.getNameProduct());
            stmt.setString(2, product.getUnitOfMeasure());
            stmt.setObject(3, product.getSupplierId());
            stmt.setDouble(4, product.getCurrentStock());
            stmt.setLong(5, product.getProductId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Long productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, productId);
            stmt.executeUpdate();
        }
    }

    @Override
    public Optional<Product> findById(Long productId) throws SQLException {
        String sql = "SELECT product_id, name_product, unit_of_measure, supplier_id, current_stock, created_at, updated_at FROM products WHERE product_id = ?";

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, productId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(toProduct(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Product> findByName(String name) throws SQLException {
        String sql = "SELECT product_id, name_product, unit_of_measure, supplier_id, current_stock, created_at, updated_at FROM products " +
                "WHERE LOWER(name_product) LIKE LOWER(?) ORDER BY name_product";

        List<Product> products = new ArrayList<>();

        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, "%" + name + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(toProduct(rs));
                }
            }
        }
        return products;
    }

    @Override
    public List<Product> findAll() throws SQLException {
        String sql = "SELECT product_id, name_product, unit_of_measure, supplier_id, current_stock, created_at, updated_at FROM products ORDER BY name_product";

        List<Product> products = new ArrayList<>();

        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                products.add(toProduct(rs));
            }
        }
        return products;
    }

    private Product toProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getLong("product_id"));
        product.setNameProduct(rs.getString("name_product"));
        product.setUnitOfMeasure(rs.getString("unit_of_measure"));

        long supplierId = rs.getLong("supplier_id");
        if (!rs.wasNull()) {
            product.setSupplierId(supplierId);
        }

        product.setCurrentStock(rs.getDouble("current_stock"));
        product.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        product.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return product;
    }
}