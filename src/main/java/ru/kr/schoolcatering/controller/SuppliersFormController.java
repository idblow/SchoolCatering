package ru.kr.schoolcatering.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.kr.schoolcatering.model.Supplier;
import ru.kr.schoolcatering.Service.SupplierService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.sql.SQLException;

public class SuppliersFormController {

    @FXML
    private Label nameLabel;
    @FXML
    private Label contactLabel;
    @FXML
    private Label phoneLabel;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Label innLabel;
    @FXML
    private TextField nameTF;
    @FXML
    private TextField ContactTF;
    @FXML
    private TextField PhoneTF;
    @FXML
    private TextField INNTF;

    private final SupplierService supplierService = new SupplierService();
    private Supplier editingSupplier;

    @FXML
    public void initialize() {
        updateTexts();
    }

    public void setSupplier(Supplier supplier) {
        this.editingSupplier = supplier;
        if (supplier != null) {
            nameTF.setText(supplier.getName());
            ContactTF.setText(supplier.getContactPerson());
            PhoneTF.setText(supplier.getPhone());
            INNTF.setText(supplier.getInn());
        }
    }

    public void updateTexts() {
        nameLabel.setText(LocaleManager.getString("supplier.name"));
        contactLabel.setText(LocaleManager.getString("supplier.contact"));
        phoneLabel.setText(LocaleManager.getString("supplier.phone"));
        innLabel.setText(LocaleManager.getString("supplier.inn"));
        saveButton.setText(LocaleManager.getString("form.save"));
        cancelButton.setText(LocaleManager.getString("form.cancel"));
    }


    @FXML
    private void onSaveClick() {
        if (nameTF.getText().trim().isEmpty()) {
            DialogManager.showWarning(LocaleManager.getString("supplier.name_required"));
            return;
        }

        try {
            Supplier supplier = new Supplier();
            supplier.setName(nameTF.getText().trim());
            supplier.setContactPerson(ContactTF.getText().trim());
            supplier.setPhone(PhoneTF.getText().trim());
            supplier.setInn(INNTF.getText().trim());

            if (editingSupplier == null) {
                supplierService.addSupplier(supplier);
                DialogManager.showInfo(LocaleManager.getString("supplier.add_success"));
            } else {
                supplier.setSupplierId(editingSupplier.getSupplierId());
                supplierService.updateSupplier(supplier);
                DialogManager.showInfo(LocaleManager.getString("supplier.edit_success"));
            }

            Stage stage = (Stage) nameTF.getScene().getWindow();
            stage.close();

        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("common.error"),
                    LocaleManager.getString("supplier.save_error") + e.getMessage());
        }
    }

    @FXML
    private void onCancelClick() {
        Stage stage = (Stage) nameTF.getScene().getWindow();
        stage.close();
    }
}