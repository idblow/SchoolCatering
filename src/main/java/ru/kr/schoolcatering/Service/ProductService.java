package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.ProductDao;
import ru.kr.schoolcatering.DAO.impl.ProductDaoImpl;
import ru.kr.schoolcatering.model.Product;

import java.sql.SQLException;
import java.util.List;

public class ProductService {

    private final ProductDao productDao;

    public ProductService() {
        this.productDao = new ProductDaoImpl();
    }

    public Long addProduct(Product product) throws SQLException {
        validateProduct(product);
        return productDao.insert(product);
    }

    public void updateProduct(Product product) throws SQLException {
        if (product.getProductId() == null) {
            throw new IllegalArgumentException("ID null");
        }
        validateProduct(product);
        productDao.update(product);
    }

    public void deleteProduct(Long productId) throws SQLException {
        if (productId == null) {
            throw new IllegalArgumentException("ID null");
        }
        productDao.delete(productId);
    }

    public List<Product> searchProductsByName(String name) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            return getAllProducts();
        }
        return productDao.findByName(name);
    }

    public List<Product> getAllProducts() throws SQLException {
        return productDao.findAll();
    }

    private void validateProduct(Product product) {
        if (product.getNameProduct() == null || product.getNameProduct().trim().isEmpty()) {
            throw new IllegalArgumentException("Название продукта не может быть пустым");
        }
        if (product.getUnitOfMeasure() == null || product.getUnitOfMeasure().trim().isEmpty()) {
            throw new IllegalArgumentException("Единица измерения не может быть пустой");
        }
        if (product.getCurrentStock() == null) {
            product.setCurrentStock(0.0);
        }
    }
}