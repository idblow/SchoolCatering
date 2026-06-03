package ru.kr.schoolcatering.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.kr.schoolcatering.model.Product;
import ru.kr.schoolcatering.model.Supplier;
import ru.kr.schoolcatering.Service.ProductService;
import ru.kr.schoolcatering.Service.SupplierService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.sql.SQLException;
import java.util.List;

public class ProductsFormController {

    @FXML
    private Label nameLabel;
    @FXML
    private Label unitLabel;
    @FXML
    private Label supplierLabel;
    @FXML
    private Label stockLabel;

    @FXML
    private TextField nameTF;
    @FXML
    private TextField unitTF;
    @FXML
    private ComboBox<Supplier> supplierCB;
    @FXML
    private TextField stockTF;

    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;


    private final ProductService productService = new ProductService();
    private final SupplierService supplierService = new SupplierService();
    private Product editingProduct;

    @FXML
    public void initialize() {
        loadSuppliers();
        updateTexts();
    }

    public void updateTexts() {

        nameLabel.setText(LocaleManager.getString("product.name"));
        unitLabel.setText(LocaleManager.getString("product.unit"));
        supplierLabel.setText(LocaleManager.getString("product.supplier"));
        stockLabel.setText(LocaleManager.getString("product.stock"));

        saveButton.setText(LocaleManager.getString("button.add"));
        cancelButton.setText(LocaleManager.getString("button.cancel"));
    }

    private void loadSuppliers() {
        try {
            List<Supplier> suppliers = supplierService.getAllSuppliers();
            supplierCB.getItems().addAll(suppliers);
            supplierCB.setCellFactory(lv -> new javafx.scene.control.ListCell<Supplier>() {
                @Override
                protected void updateItem(Supplier item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getName());
                }
            });
            supplierCB.setButtonCell(new javafx.scene.control.ListCell<Supplier>() {
                @Override
                protected void updateItem(Supplier item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getName());
                }
            });
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("common.error"),
                    "Не удалось загрузить поставщиков: " + e.getMessage());
        }
    }

    public void setProduct(Product product) {
        this.editingProduct = product;
        if (product != null) {
            nameTF.setText(product.getNameProduct());
            unitTF.setText(product.getUnitOfMeasure());
            stockTF.setText(String.valueOf(product.getCurrentStock()));
            for (Supplier s : supplierCB.getItems()) {
                if (s.getSupplierId().equals(product.getSupplierId())) {
                    supplierCB.setValue(s);
                    break;
                }
            }
        }
    }

    @FXML
    private void onSaveClick() {
        if (nameTF.getText().trim().isEmpty()) {
            DialogManager.showWarning(LocaleManager.getString("product.name_required"));
            return;
        }
        if (unitTF.getText().trim().isEmpty()) {
            DialogManager.showWarning(LocaleManager.getString("product.unit_required"));
            return;
        }

        try {
            Product product = new Product();
            product.setNameProduct(nameTF.getText().trim());
            product.setUnitOfMeasure(unitTF.getText().trim());

            if (supplierCB.getValue() != null) {
                product.setSupplierId(supplierCB.getValue().getSupplierId());
            }

            if (!stockTF.getText().trim().isEmpty()) {
                product.setCurrentStock(Double.valueOf(stockTF.getText().trim()));
            } else {
                product.setCurrentStock(0.0);
            }


            if (editingProduct == null) {
                productService.addProduct(product);
                DialogManager.showInfo(LocaleManager.getString("product.add_success"));
            } else {
                product.setProductId(editingProduct.getProductId());
                productService.updateProduct(product);
                DialogManager.showInfo(LocaleManager.getString("product.edit_success"));
            }

            Stage stage = (Stage) nameTF.getScene().getWindow();
            stage.close();

        } catch (NumberFormatException e) {
            DialogManager.showWarning(LocaleManager.getString("common.invalid_number"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @FXML
    private void onCancelClick() {
        Stage stage = (Stage) nameTF.getScene().getWindow();
        stage.close();
    }
}