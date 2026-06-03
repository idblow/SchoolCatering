package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.SupplierDao;
import ru.kr.schoolcatering.DAO.impl.SupplierDaoImpl;
import ru.kr.schoolcatering.model.Supplier;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SupplierService {

    private final SupplierDao supplierDao;

    public SupplierService() {
        this.supplierDao = new SupplierDaoImpl();
    }

    public Long addSupplier(Supplier supplier) throws SQLException {
        validateSupplier(supplier);
        return supplierDao.insert(supplier);
    }


    public void updateSupplier(Supplier supplier) throws SQLException {
        if (supplier.getSupplierId() == null) {
            throw new IllegalArgumentException("ID null");
        }
        validateSupplier(supplier);
        supplierDao.update(supplier);
    }


    public void deleteSupplier(Long supplierId) throws SQLException {
        if (supplierId == null) {
            throw new IllegalArgumentException("ID null");
        }
        supplierDao.delete(supplierId);
    }


    public Optional<Supplier> getSupplierById(Long supplierId) throws SQLException {
        return supplierDao.findById(supplierId);
    }

    public List<Supplier> getAllSuppliers() throws SQLException {
        return supplierDao.findAll();
    }

    private void validateSupplier(Supplier supplier) {
        if (supplier.getName() == null || supplier.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Название не может быть пустым");
        }
    }
}