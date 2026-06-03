package ru.kr.schoolcatering.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.kr.schoolcatering.model.Product;
import ru.kr.schoolcatering.model.Supplier;
import ru.kr.schoolcatering.Service.ProductService;
import ru.kr.schoolcatering.Service.SupplierService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductsController {

    @FXML
    private Label titleLabel;
    @FXML
    private Button addButton;
    @FXML
    private Button editButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button searchButton;
    @FXML
    private TableView<Product> productsTable;
    @FXML
    private TableColumn<Product, String> NameCol;
    @FXML
    private TableColumn<Product, String> UnitCol;
    @FXML
    private TableColumn<Product, String> SupplinerCol;
    @FXML
    private TableColumn<Product, Number> StockCol;
    @FXML
    private TextField searchTF;

    private final ProductService productService = new ProductService();
    private final SupplierService supplierService = new SupplierService();
    private final Map<Long, String> supplierCache = new HashMap<>();
    private ObservableList<Product> productList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        NameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNameProduct()));
        UnitCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUnitOfMeasure()));
        SupplinerCol.setCellValueFactory(cellData -> new SimpleStringProperty(getSupplierName(cellData.getValue().getSupplierId())));
        StockCol.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getCurrentStock().doubleValue()));
        updateTexts();
        loadData();
    }

    private void loadData() {
        try {
            List<Product> products = productService.getAllProducts();
            productList.setAll(products);
            productsTable.setItems(productList);
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("product.load_error") + e.getMessage());
        }
    }

    public void updateTexts() {
        titleLabel.setText(LocaleManager.getString("product.title"));
        addButton.setText(LocaleManager.getString("product.add"));
        editButton.setText(LocaleManager.getString("product.edit"));
        deleteButton.setText(LocaleManager.getString("product.delete"));
        searchButton.setText(LocaleManager.getString("product.search"));
        searchTF.setPromptText(LocaleManager.getString("product.enter_name"));

        NameCol.setText(LocaleManager.getString("product.name"));
        UnitCol.setText(LocaleManager.getString("product.unit"));
        SupplinerCol.setText(LocaleManager.getString("product.supplier"));
        StockCol.setText(LocaleManager.getString("product.stock"));
    }

    private String getSupplierName(Long supplierId) {
        if (supplierId == null) {
            return "Не указан";
        }
        if (supplierCache.containsKey(supplierId)) {
            return supplierCache.get(supplierId);
        }
        try {
            Supplier supplier = supplierService.getSupplierById(supplierId).orElse(null);
            String name = supplier != null ? supplier.getName() : "Не найден";
            supplierCache.put(supplierId, name);
            return name;
        } catch (SQLException e) {
            return "Ошибка";
        }
    }

    @FXML
    private void onAddClick() {
        openForm(null);
    }

    @FXML
    private void onEditClick() {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("product.select_edit"));
            return;
        }
        openForm(selected);
    }

    @FXML
    private void onDeleteClick() {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("product.select_delete"));
            return;
        }

        if (DialogManager.showConfirmation(LocaleManager.getString("product.delete_confirm") + selected.getNameProduct() + "?")) {
            try {
                productService.deleteProduct(selected.getProductId());
                loadData();
                DialogManager.showInfo(LocaleManager.getString("product.deleted"));
            } catch (SQLException e) {
                DialogManager.showError(LocaleManager.getString("product.delete_error") + e.getMessage());
            }
        }
    }

    @FXML
    private void onSearchClick() {
        String searchText = searchTF.getText().trim();
        if (searchText.isEmpty()) {
            loadData();
            return;
        }

        try {
            List<Product> products = productService.searchProductsByName(searchText);
            productList.setAll(products);
            productsTable.setItems(productList);
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("product.search_error") + e.getMessage());
        }
    }

    private void openForm(Product product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kr/schoolcatering/products_form.fxml"));
            Parent root = loader.load();

            ProductsFormController controller = loader.getController();
            controller.setProduct(product);

            Stage stage = new Stage();
            stage.setTitle(product == null ? LocaleManager.getString("product.add") : LocaleManager.getString("product.edit"));
            stage.setScene(new Scene(root, 450, 450));
            stage.setResizable(false);
            stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            stage.initOwner(productsTable.getScene().getWindow());
            stage.showAndWait();

            loadData();
            supplierCache.clear();

        } catch (IOException e) {
            DialogManager.showError(LocaleManager.getString("product.save_error") + e.getMessage());
        }
    }
}