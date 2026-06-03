package ru.kr.schoolcatering.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.kr.schoolcatering.model.Supplier;
import ru.kr.schoolcatering.Service.SupplierService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class SuppliersController {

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
    private TableView<Supplier> suppliersTable;
    @FXML
    private TableColumn<Supplier, String> NameCol;
    @FXML
    private TableColumn<Supplier, String> ContactCol;
    @FXML
    private TableColumn<Supplier, String> PhoneCol;
    @FXML
    private TableColumn<Supplier, String> INNCol;
    @FXML
    private TextField searchTF;

    private final SupplierService supplierService = new SupplierService();
    private ObservableList<Supplier> supplierList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        NameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getName()));
        ContactCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getContactPerson()));
        PhoneCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPhone()));
        INNCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getInn()));
        updateTexts();
        loadData();
    }

    private void loadData() {
        try {
            List<Supplier> suppliers = supplierService.getAllSuppliers();
            supplierList.setAll(suppliers);
            suppliersTable.setItems(supplierList);
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("supplier.load_error") + e.getMessage());
        }
    }

    public void updateTexts() {
        titleLabel.setText(LocaleManager.getString("supplier.title"));
        addButton.setText(LocaleManager.getString("supplier.add"));
        editButton.setText(LocaleManager.getString("supplier.edit"));
        deleteButton.setText(LocaleManager.getString("supplier.delete"));
        searchButton.setText(LocaleManager.getString("supplier.search"));
        searchTF.setPromptText(LocaleManager.getString("supplier.enter_name"));

        NameCol.setText(LocaleManager.getString("supplier.name"));
        ContactCol.setText(LocaleManager.getString("supplier.contact"));
        PhoneCol.setText(LocaleManager.getString("supplier.phone"));
        INNCol.setText(LocaleManager.getString("supplier.inn"));
    }
    @FXML
    private void onAddClick() {
        openForm(null);
    }

    @FXML
    private void onEditClick() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("supplier.select_edit"));
            return;
        }
        openForm(selected);
    }

    @FXML
    private void onDeleteClick() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("supplier.select_delete"));
            return;
        }

        if (DialogManager.showConfirmation(LocaleManager.getString("supplier.delete_confirm") + selected.getName() + "?")) {
            try {
                supplierService.deleteSupplier(selected.getSupplierId());
                loadData();
                DialogManager.showInfo(LocaleManager.getString("supplier.deleted"));
            } catch (SQLException e) {
                DialogManager.showError(LocaleManager.getString("supplier.delete_error") + e.getMessage());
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
            List<Supplier> suppliers = supplierService.getAllSuppliers();
            List<Supplier> filtered = suppliers.stream()
                    .filter(s -> s.getName().toLowerCase().contains(searchText.toLowerCase()))
                    .toList();
            supplierList.setAll(filtered);
            suppliersTable.setItems(supplierList);
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("supplier.search_error") + e.getMessage());
        }
    }

    private void openForm(Supplier supplier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kr/schoolcatering/suppliers_form.fxml"));
            Parent root = loader.load();

            SuppliersFormController controller = loader.getController();
            controller.setSupplier(supplier);

            Stage stage = new Stage();
            stage.setTitle(supplier == null ? LocaleManager.getString("supplier.add") : LocaleManager.getString("supplier.edit"));
            stage.setScene(new Scene(root, 400, 350));
            stage.setResizable(false);
            stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            stage.initOwner(suppliersTable.getScene().getWindow());
            stage.showAndWait();

            loadData();

        } catch (IOException e) {
            DialogManager.showError(LocaleManager.getString("supplier.save_error") + e.getMessage());
        }
    }
}