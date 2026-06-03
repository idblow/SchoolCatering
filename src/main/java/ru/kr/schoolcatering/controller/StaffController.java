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
import ru.kr.schoolcatering.model.Staff;
import ru.kr.schoolcatering.Service.StaffService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class StaffController {

    public Label titleLabel;
    public Button addButton;
    public Button editButton;
    public Button deleteButton;
    public Button searchButton;
    @FXML
    private TableView<Staff> staffTable;
    @FXML
    private TableColumn<Staff, String> LastNameCol;
    @FXML
    private TableColumn<Staff, String> NameCol;
    @FXML
    private TableColumn<Staff, String> PatronymicCol;
    @FXML
    private TableColumn<Staff, String> PostCol;
    @FXML
    private TextField searchTF;

    private final StaffService staffService = new StaffService();
    private ObservableList<Staff> staffList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        LastNameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLastName()));
        NameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFirstName()));
        PatronymicCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPatronymic()));
        PostCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPost()));
        updateTexts();
        loadData();
    }

    public void updateTexts() {
        titleLabel.setText(LocaleManager.getString("staff.title"));
        addButton.setText(LocaleManager.getString("staff.add"));
        editButton.setText(LocaleManager.getString("staff.edit"));
        deleteButton.setText(LocaleManager.getString("staff.delete"));
        searchButton.setText(LocaleManager.getString("staff.search"));
        searchTF.setPromptText(LocaleManager.getString("staff.enter_lastname"));

        LastNameCol.setText(LocaleManager.getString("staff.lastname"));
        NameCol.setText(LocaleManager.getString("staff.firstname"));
        PatronymicCol.setText(LocaleManager.getString("staff.patronymic"));
        PostCol.setText(LocaleManager.getString("staff.post"));
    }

    private void loadData() {
        try {
            List<Staff> staff = staffService.getAllStaff();
            staffList.setAll(staff);
            staffTable.setItems(staffList);
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("staff.load_error"));
            e.printStackTrace();
        }
    }

    @FXML
    private void onAddClick() {
        openForm(null);
    }

    @FXML
    private void onEditClick() {
        Staff selected = staffTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("staff.select_edit"));
            return;
        }
        openForm(selected);
    }

    @FXML
    private void onDeleteClick() {
        Staff selected = staffTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("staff.select_delete"));
            return;
        }

        if (DialogManager.showConfirmation(LocaleManager.getString("staff.delete_confirm") + selected.getLastName() + " " + selected.getFirstName() + "?")) {
            try {
                staffService.deleteStaff(selected.getStaffId());
                loadData();
                DialogManager.showInfo(LocaleManager.getString("staff.deleted"));
            } catch (SQLException e) {
                DialogManager.showError(LocaleManager.getString("staff.delete_error") + e.getMessage());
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
            List<Staff> allStaff = staffService.getAllStaff();
            List<Staff> filtered = allStaff.stream()
                    .filter(s -> s.getLastName().toLowerCase().contains(searchText.toLowerCase()) ||
                            s.getLogin().toLowerCase().contains(searchText.toLowerCase()))
                    .toList();
            staffList.setAll(filtered);
            staffTable.setItems(staffList);
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("staff.search_error") + e.getMessage());
        }
    }

    private void openForm(Staff staff) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kr/schoolcatering/staff_form.fxml"));
            Parent root = loader.load();

            StaffFormController controller = loader.getController();
            controller.setStaff(staff);

            Stage stage = new Stage();
            stage.setTitle(staff == null ? LocaleManager.getString("staff.add") : LocaleManager.getString("staff.edit"));
            stage.setScene(new Scene(root, 450, 500));
            stage.setResizable(false);
            stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            stage.initOwner(staffTable.getScene().getWindow());
            stage.showAndWait();

            loadData();

        } catch (IOException e) {
            DialogManager.showError(LocaleManager.getString("staff.save_error") + e.getMessage());
        }
    }
}