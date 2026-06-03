package ru.kr.schoolcatering.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.kr.schoolcatering.model.Student;
import ru.kr.schoolcatering.Service.AccountService;
import ru.kr.schoolcatering.Service.GradeService;
import ru.kr.schoolcatering.Service.StudentService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class StudentController {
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
    private Button topupButton;
    @FXML
    private TableView<Student> studentsTable;
    @FXML
    private TableColumn<Student, String> LastNameCol;
    @FXML
    private TableColumn<Student, String> NameCol;
    @FXML
    private TableColumn<Student, String> PatronymicCol;
    @FXML
    private TableColumn<Student, String> GradeCol;
    @FXML
    private TableColumn<Student, Number> BalanceCol;
    @FXML
    private TextField searchTF;

    private final StudentService studentService = new StudentService();
    private final GradeService gradeService = new GradeService();
    private final AccountService accountService = new AccountService();

    private final Map<Long, String> gradeCache = new ConcurrentHashMap<>();
    private final Map<Long, Double> balanceCache = new ConcurrentHashMap<>();

    private ObservableList<Student> studentList = FXCollections.observableArrayList();

    @FXML
    public void initialize() throws SQLException {
        LastNameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLastName()));
        NameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFirstName()));
        PatronymicCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPatronymic()));
        GradeCol.setCellValueFactory(cellData -> new SimpleStringProperty(getGradeName(cellData.getValue().getGradeId())));
        BalanceCol.setCellValueFactory(cellData -> new SimpleDoubleProperty(getBalance(cellData.getValue().getStudentId())));
        updateTexts();
        loadData();
    }

    private void loadData() throws SQLException {
        List<Student> students = studentService.getAllStudents();
        students.sort((s1, s2) -> {
            String grade1 = getGradeName(s1.getGradeId());
            String grade2 = getGradeName(s2.getGradeId());
            return grade1.compareTo(grade2);
        });
        studentList.setAll(students);
        studentsTable.setItems(studentList);

    }

    private String getGradeName(Long gradeId) {
        if (gradeCache.containsKey(gradeId)) {
            return gradeCache.get(gradeId);
        }

        try {
            String name = gradeService.getGradeNameById(gradeId);
            gradeCache.put(gradeId, name);
            return name;
        } catch (SQLException e) {
            return String.valueOf(gradeId);
        }
    }


    private double getBalance(Long studentId) {
        if (balanceCache.containsKey(studentId)) {
            return balanceCache.get(studentId);
        }
        try {
            double balance = accountService.getBalance(studentId);
            balanceCache.put(studentId, balance);
            return balance;
        } catch (SQLException e) {
            return 0.0;
        }
    }

    @FXML
    private void onAddClick() throws SQLException, IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kr/schoolcatering/student_form.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setTitle(LocaleManager.getString("student.add"));
        stage.setScene(new Scene(root, 400, 480));
        stage.setResizable(false);
        stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
        stage.initOwner(studentsTable.getScene().getWindow());
        stage.showAndWait();

        loadData();
    }

    @FXML
    private void onEditClick() throws SQLException, IOException {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("student.select_edit"));
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kr/schoolcatering/student_form.fxml"));
        Parent root = loader.load();

        StudentFormController controller = loader.getController();
        controller.setStudent(selected);

        Stage stage = new Stage();
        stage.setTitle(LocaleManager.getString("student.edit"));
        stage.setScene(new Scene(root, 400, 460));
        stage.setResizable(false);
        stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
        stage.initOwner(studentsTable.getScene().getWindow());
        stage.showAndWait();

        loadData();
    }


    public void updateTexts() {
        titleLabel.setText(LocaleManager.getString("student.title"));
        addButton.setText(LocaleManager.getString("student.add"));
        editButton.setText(LocaleManager.getString("student.edit"));
        deleteButton.setText(LocaleManager.getString("student.delete"));
        searchButton.setText(LocaleManager.getString("student.search"));
        topupButton.setText(LocaleManager.getString("student.topup"));

        LastNameCol.setText(LocaleManager.getString("student.lastname"));
        NameCol.setText(LocaleManager.getString("student.firstname"));
        PatronymicCol.setText(LocaleManager.getString("student.patronymic"));
        GradeCol.setText(LocaleManager.getString("student.grade"));
        BalanceCol.setText(LocaleManager.getString("student.balance"));
    }

    @FXML
    private void onDeleteClick() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("student.select_delete"));
            return;
        }

        if (DialogManager.showConfirmation(LocaleManager.getString("student.delete_confirm") + selected.getLastName() + "?")) {
            try {
                studentService.deleteStudent(selected.getStudentId());
                balanceCache.remove(selected.getStudentId());
                loadData();
                DialogManager.showInfo(LocaleManager.getString("student.deleted"));
            } catch (SQLException e) {
                DialogManager.showError(LocaleManager.getString("student.delete_error") + e.getMessage());
            }
        }
    }

    @FXML
    private void onSearchClick() throws SQLException {
        String searchText = searchTF.getText().trim();
        if (searchText.isEmpty()) {
            loadData();
            return;
        }

        try {
            List<Student> students = studentService.searchByLastName(searchText);
            studentList.setAll(students);
            studentsTable.setItems(studentList);
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("student.search_error") + e.getMessage());
        }
    }
    @FXML
    private void onTopUpClick(ActionEvent actionEvent) throws SQLException {

        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("student.select_topup"));
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(LocaleManager.getString("student.topup"));
        dialog.setHeaderText(selected.getLastName() + " " + selected.getFirstName() + " " + selected.getPatronymic());
        dialog.setContentText(LocaleManager.getString("student.enter_amount"));

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {

            double summ = Double.parseDouble(result.get());
            if (summ <= 0) {
                DialogManager.showWarning(LocaleManager.getString("student.amount_positive"));
                return;
            }

            accountService.topUpBalance(selected.getStudentId(), summ);
            loadData();
            DialogManager.showInfo(LocaleManager.getString("student.balance_updated"), String.format("%.2f ₽", summ));

        }

    }
}