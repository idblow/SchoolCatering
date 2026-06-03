package ru.kr.schoolcatering.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import lombok.Builder;
import ru.kr.schoolcatering.Service.AuthService;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.io.IOException;
import java.sql.SQLException;

public class MainController {
    @FXML
    private Button btnLogout;
    @FXML
    private Button btnStudents;
    @FXML
    private Button btnSale;
    @FXML
    private Button btnReports;
    @FXML
    private Button btnStaff;
    @FXML
    private Button btnSuppliers;
    @FXML
    private Button btnProducts;
    @FXML
    private Button btnMenu;
    @FXML
    private Button btnDishes;
    @FXML
    private StackPane stackArea;

    @FXML private Button langButton;

    private final AuthService authService = new AuthService();
    private String currentPagePath = "/ru/kr/schoolcatering/student.fxml";

    @FXML
    public void initialize() {}

    @FXML
    private void onStudentsClick() throws IOException {
        currentPagePath = "/ru/kr/schoolcatering/student.fxml";
        loadPage(currentPagePath);
    }

    @FXML
    private void onDishesClick() throws IOException {
        currentPagePath = "/ru/kr/schoolcatering/dishes.fxml";
        loadPage(currentPagePath);
    }

    @FXML
    private void onMenuClick() throws IOException {
        currentPagePath = "/ru/kr/schoolcatering/menu.fxml";
        loadPage(currentPagePath);
    }


    @FXML
    private void onProductsClick() throws IOException {
        currentPagePath = "/ru/kr/schoolcatering/products.fxml";
        loadPage(currentPagePath);
    }

    @FXML
    private void onSuppliersClick() throws IOException {
        currentPagePath ="/ru/kr/schoolcatering/suppliers.fxml";
        loadPage(currentPagePath);
    }

    @FXML
    private void onStaffClick() throws IOException {
        currentPagePath ="/ru/kr/schoolcatering/staff.fxml";
        loadPage(currentPagePath);
    }

    @FXML
    private void onReportsClick() throws IOException {
        currentPagePath = "/ru/kr/schoolcatering/reports.fxml";
        loadPage(currentPagePath);
    }

    @FXML
    private void onSaleClick() throws IOException {
        currentPagePath = "/ru/kr/schoolcatering/sale.fxml";
        loadPage(currentPagePath);
    }

    @FXML
    private void onLogout() throws SQLException {
        authService.logout();
        Platform.exit();
    }

    private void updateTexts() {
        if (btnStudents != null) btnStudents.setText(LocaleManager.getString("menu.students"));
        if (btnDishes != null) btnDishes.setText(LocaleManager.getString("menu.dishes"));
        if (btnMenu != null) btnMenu.setText(LocaleManager.getString("menu.menu"));
        if (btnProducts != null) btnProducts.setText(LocaleManager.getString("menu.products"));
        if (btnSuppliers != null) btnSuppliers.setText(LocaleManager.getString("menu.suppliers"));
        if (btnStaff != null) btnStaff.setText(LocaleManager.getString("menu.staff"));
        if (btnReports != null) btnReports.setText(LocaleManager.getString("menu.reports"));
        if (btnSale != null) btnSale.setText(LocaleManager.getString("menu.sale"));
        if (btnLogout != null) btnLogout.setText(LocaleManager.getString("button.logout"));
        Stage stage = (Stage) stackArea.getScene().getWindow();
        stage.setTitle(LocaleManager.getString("app.title"));
    }

    private void refreshCurrentPage() throws IOException {
        if (currentPagePath != null && !stackArea.getChildren().isEmpty()) {
            loadPage(currentPagePath);
        }
    }


    @FXML
    private void switchLanguage() throws IOException {
        if (LocaleManager.getCurrentLocale().equals(LocaleManager.RUSSIAN)) {
            LocaleManager.setLocale(LocaleManager.ENGLISH);
            langButton.setText("US");
        } else if (LocaleManager.getCurrentLocale().equals(LocaleManager.ENGLISH)) {
            LocaleManager.setLocale(LocaleManager.TURKISH);
            langButton.setText("TR");
        } else {
            LocaleManager.setLocale(LocaleManager.RUSSIAN);
            langButton.setText("RU");
        }
        updateTexts();
        refreshCurrentPage();
    }

    private void loadPage(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent page = loader.load();
        stackArea.getChildren().clear();
        stackArea.getChildren().add(page);

    }
}