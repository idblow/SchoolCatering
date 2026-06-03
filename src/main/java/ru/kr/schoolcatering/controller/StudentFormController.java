package ru.kr.schoolcatering.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.kr.schoolcatering.model.Grade;
import ru.kr.schoolcatering.model.Student;
import ru.kr.schoolcatering.Service.GradeService;
import ru.kr.schoolcatering.Service.StudentService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class StudentFormController {

    @FXML
    private Label lastNameLabel;
    @FXML
    private Label firstNameLabel;
    @FXML
    private Label patronymicLabel;
    @FXML
    private Label gradeLabel;
    @FXML
    private Label birthDateLabel;
    @FXML
    private Label restrictionsLabel;
    @FXML
    private Label balanceLabel;

    @FXML
    private TextField patronymicTF;
    @FXML
    private ComboBox<Grade> gradeCB;
    @FXML
    private TextField restrictTF;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;
    @FXML
    private DatePicker birthDatePick;
    @FXML
    private TextField lastNameTF;
    @FXML
    private TextField NameTF;


    private final StudentService studentService = new StudentService();
    private final GradeService gradeService = new GradeService();

    private Student editingStudent;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    public void initialize() {
        try {
            loadGrades();
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("common.error"));
        }
        updateTexts();
    }
    public void updateTexts() {

        lastNameLabel.setText(LocaleManager.getString("student.lastname"));
        firstNameLabel.setText(LocaleManager.getString("student.firstname"));
        patronymicLabel.setText(LocaleManager.getString("student.patronymic"));
        gradeLabel.setText(LocaleManager.getString("student.grade"));
        birthDateLabel.setText(LocaleManager.getString("student.birth_date"));
        restrictionsLabel.setText(LocaleManager.getString("student.restrictions"));

        saveButton.setText(LocaleManager.getString("button.add"));
        cancelButton.setText(LocaleManager.getString("button.cancel"));
    }


    private void loadGrades() throws SQLException {
        List<Grade> grades = gradeService.getAllGrades();
        gradeCB.getItems().addAll(grades);

        gradeCB.setCellFactory(lv -> new javafx.scene.control.ListCell<Grade>() {
            @Override
            protected void updateItem(Grade item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getGradeName());
            }
        });
        gradeCB.setButtonCell(new javafx.scene.control.ListCell<Grade>() {
            @Override
            protected void updateItem(Grade item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getGradeName());
            }
        });
    }

    public void setStudent(Student student) {
        this.editingStudent = student;
        if (student != null) {
            lastNameTF.setText(student.getLastName());
            NameTF.setText(student.getFirstName());

            if (student.getPatronymic() != null) {
                patronymicTF.setText(student.getPatronymic());
            } else {
                patronymicTF.setText("");
            }

            birthDatePick.setValue(student.getBirthDate());

            if (student.getDietaryRestrictions() != null) {
                restrictTF.setText(student.getDietaryRestrictions());
            } else {
                restrictTF.setText("");
            }

            for (Grade g : gradeCB.getItems()) {
                if (g.getGradeId().equals(student.getGradeId())) {
                    gradeCB.setValue(g);
                    break;
                }
            }
        }
    }

    @FXML
    private void onSaveClick() {

        if (lastNameTF.getText() == null || lastNameTF.getText().trim().isEmpty()) {
            DialogManager.showWarning(LocaleManager.getString("common.warning"),
                    LocaleManager.getString("student.lastname_required"));
            return;
        }
        if (NameTF.getText() == null || NameTF.getText().trim().isEmpty()) {
            DialogManager.showWarning(LocaleManager.getString("common.warning"),
                    LocaleManager.getString("student.firstname_required"));
            return;
        }
        if (gradeCB.getValue() == null) {
            DialogManager.showWarning(LocaleManager.getString("common.warning"),
                    LocaleManager.getString("student.grade_required"));
            return;
        }
        if (birthDatePick.getValue() == null) {
            DialogManager.showWarning(LocaleManager.getString("common.warning"),
                    LocaleManager.getString("student.birth_date_required"));
            return;
        }

        try {
            Student student = new Student();
            student.setLastName(lastNameTF.getText().trim());
            student.setFirstName(NameTF.getText().trim());

            String patronymic = patronymicTF.getText();
            student.setPatronymic(patronymic == null || patronymic.trim().isEmpty() ? null : patronymic.trim());

            student.setGradeId(gradeCB.getValue().getGradeId());
            student.setBirthDate(birthDatePick.getValue());

            String restrictions = restrictTF.getText();
            student.setDietaryRestrictions(restrictions == null || restrictions.trim().isEmpty() ? null : restrictions.trim());

            if (editingStudent == null) {
                studentService.addStudent(student);
                DialogManager.showInfo(LocaleManager.getString("student.add_success"));
            } else {
                student.setStudentId(editingStudent.getStudentId());
                studentService.updateStudent(student);
                DialogManager.showInfo(LocaleManager.getString("student.edit_success"));
            }

            Stage stage = (Stage) lastNameTF.getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            DialogManager.showError(LocaleManager.getString("common.error"));
        }
    }

    @FXML
    private void onCancelClick() {
        Stage stage = (Stage) lastNameTF.getScene().getWindow();
        stage.close();
    }
}