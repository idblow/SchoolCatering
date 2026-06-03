package ru.kr.schoolcatering.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.kr.schoolcatering.model.Staff;
import ru.kr.schoolcatering.Service.StaffService;
import ru.kr.schoolcatering.tools.DialogManager;

import java.sql.SQLException;

public class StaffFormController {

    @FXML
    private Label titleLabel;
    @FXML
    private TextField lastNameTF;
    @FXML
    private TextField firstNameTF;
    @FXML
    private TextField patronymicTF;
    @FXML
    private TextField postTF;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;

    private final StaffService staffService = new StaffService();
    private Staff editingStaff;

    public void setStaff(Staff staff) {
        this.editingStaff = staff;
        if (staff != null) {
            titleLabel.setText("Редактирование сотрудника");
            lastNameTF.setText(staff.getLastName());
            firstNameTF.setText(staff.getFirstName());
            patronymicTF.setText(staff.getPatronymic());
            postTF.setText(staff.getPost());
        } else {
            titleLabel.setText("Добавление сотрудника");
        }
    }

    @FXML
    private void onSaveClick() {
        if (lastNameTF.getText().trim().isEmpty()) {
            DialogManager.showWarning("Внимание", "Введите фамилию");
            return;
        }
        if (firstNameTF.getText().trim().isEmpty()) {
            DialogManager.showWarning("Внимание", "Введите имя");
            return;
        }

        try {
            Staff staff = new Staff();
            staff.setLastName(lastNameTF.getText().trim());
            staff.setFirstName(firstNameTF.getText().trim());
            staff.setPatronymic(patronymicTF.getText().trim());
            staff.setPost(postTF.getText().trim());

            // Заполняем обязательные поля для БД значениями по умолчанию
            staff.setLogin("default_" + System.currentTimeMillis());
            staff.setPasswordHash("default");
            staff.setRole("USER");

            if (editingStaff == null) {
                staffService.addStaff(staff);
                DialogManager.showInfo("Успех", "Сотрудник добавлен");
            } else {
                staff.setStaffId(editingStaff.getStaffId());
                staffService.updateStaff(staff);
                DialogManager.showInfo("Успех", "Сотрудник обновлён");
            }

            Stage stage = (Stage) lastNameTF.getScene().getWindow();
            stage.close();

        } catch (SQLException e) {
            DialogManager.showError("Ошибка", "Не удалось сохранить: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelClick() {
        Stage stage = (Stage) lastNameTF.getScene().getWindow();
        stage.close();
    }
}