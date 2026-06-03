package ru.kr.schoolcatering.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ru.kr.schoolcatering.model.Product;
import ru.kr.schoolcatering.model.Transaction;
import ru.kr.schoolcatering.Service.*;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReportsController {

    @FXML
    private Label titleLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private Button showButton;
    @FXML
    private Button todayButton;
    @FXML
    private Tab mealTab;
    @FXML
    private Tab financeTab;
    @FXML
    private Tab stockTab;
    @FXML
    private Label revenueTitleLabel;
    @FXML
    private Label salesCountTitleLabel;
    @FXML
    private Label cardCountTitleLabel;
    @FXML
    private Label cashCountTitleLabel;

    @FXML
    private DatePicker datePicker;

    @FXML
    private TableView<Map<String, Object>> mealReportTable;
    @FXML
    private TableColumn<Map<String, Object>, String> colMealClass;
    @FXML
    private TableColumn<Map<String, Object>, Number> colMealAte;
    @FXML
    private TableColumn<Map<String, Object>, Number> colMealTotal;
    @FXML
    private TableColumn<Map<String, Object>, String> colMealPercent;

    @FXML
    private Label revenueLabel;
    @FXML
    private Label salesCountLabel;
    @FXML
    private Label cardCountLabel;
    @FXML
    private Label cashCountLabel;
    @FXML
    private TableView<Transaction> transactionsTable;
    @FXML
    private TableColumn<Transaction, String> colTransStudent;
    @FXML
    private TableColumn<Transaction, String> colTransDish;
    @FXML
    private TableColumn<Transaction, String> colTransTime;
    @FXML
    private TableColumn<Transaction, Number> colTransSum;
    @FXML
    private TableColumn<Transaction, String> colTransMethod;

    @FXML
    private TableView<Product> stockTable;
    @FXML
    private TableColumn<Product, String> colStockName;
    @FXML
    private TableColumn<Product, String> colStockUnit;
    @FXML
    private TableColumn<Product, Number> colStockCurrent;

    private final ReportService reportService = new ReportService();
    private final StudentService studentService = new StudentService();
    private final DishService dishService = new DishService();

    @FXML
    public void initialize() {
        datePicker.setValue(LocalDate.now());

        colMealClass.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().get("class").toString()));
        colMealAte.setCellValueFactory(cellData -> new SimpleIntegerProperty((int) cellData.getValue().get("ate")));
        colMealTotal.setCellValueFactory(cellData -> new SimpleIntegerProperty((int) cellData.getValue().get("total")));
        colMealPercent.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().get("percent")) + "%"));

        colTransStudent.setCellValueFactory(cellData -> new SimpleStringProperty(getStudentName(cellData.getValue().getStudentId())));
        colTransDish.setCellValueFactory(cellData -> new SimpleStringProperty(getDishName(cellData.getValue().getDishId())));
        colTransTime.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSaleTime().toString()));
        colTransSum.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getTotalSumm().doubleValue()));
        colTransMethod.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getPaymentMethod().equals("CARD") ? "Карта" : "Наличные"));

        colStockName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNameProduct()));
        colStockUnit.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUnitOfMeasure()));
        colStockCurrent.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getCurrentStock().doubleValue()));

        loadAllReports();
        updateTexts();
    }

    private void updateTexts() {
        titleLabel.setText(LocaleManager.getString("report.title"));
        dateLabel.setText(LocaleManager.getString("report.date") + ":");
        showButton.setText(LocaleManager.getString("report.show"));
        todayButton.setText(LocaleManager.getString("report.today"));
        mealTab.setText(LocaleManager.getString("report.meal_tab"));
        financeTab.setText(LocaleManager.getString("report.finance_tab"));
        stockTab.setText(LocaleManager.getString("report.stock_tab"));
        revenueTitleLabel.setText(LocaleManager.getString("report.revenue") + ":");
        salesCountTitleLabel.setText(LocaleManager.getString("report.sales_count") + ":");
        cardCountTitleLabel.setText(LocaleManager.getString("report.card_count") + ":");
        cashCountTitleLabel.setText(LocaleManager.getString("report.cash_count") + ":");
        colMealClass.setText(LocaleManager.getString("report.class"));
        colMealAte.setText(LocaleManager.getString("report.ate"));
        colMealTotal.setText(LocaleManager.getString("report.total_students"));
        colMealPercent.setText(LocaleManager.getString("report.percent"));
        colTransStudent.setText(LocaleManager.getString("report.student"));
        colTransDish.setText(LocaleManager.getString("report.dish"));
        colTransTime.setText(LocaleManager.getString("report.time"));
        colTransSum.setText(LocaleManager.getString("report.amount"));
        colTransMethod.setText(LocaleManager.getString("report.payment"));
        colStockName.setText(LocaleManager.getString("report.product_name"));
        colStockUnit.setText(LocaleManager.getString("report.product_unit"));
        colStockCurrent.setText(LocaleManager.getString("report.product_stock"));
    }

    private String getStudentName(Long studentId) {
        try {
            return studentService.getStudentById(studentId)
                    .map(s -> s.getLastName() + " " + s.getFirstName())
                    .orElse("?");
        } catch (SQLException e) {
            return "?";
        }
    }

    private String getDishName(Long dishId) {
        try {
            return dishService.getDishById(dishId)
                    .map(d -> d.getNameDish())
                    .orElse("?");
        } catch (SQLException e) {
            return "?";
        }
    }

    private void loadAllReports() {
        loadMealReport();
        loadFinancialReport();
        loadStockReport();
    }

    private void loadMealReport() {
        try {
            List<Map<String, Object>> report = reportService.getMealReportByClass(datePicker.getValue());
            ObservableList<Map<String, Object>> data = FXCollections.observableArrayList();
            data.addAll(report);
            mealReportTable.setItems(data);
        } catch (SQLException e) {
            DialogManager.showError("Ошибка", "Не удалось загрузить отчёт по питанию: " + e.getMessage());
        }
    }

    private void loadFinancialReport() {
        try {
            Map<String, Object> report = reportService.getFinancialReport(datePicker.getValue());
            revenueLabel.setText(String.format("%.2f ₽", (double) report.get("totalRevenue")));
            salesCountLabel.setText(String.valueOf((int) report.get("totalTransactions")));
            cardCountLabel.setText(String.valueOf(report.get("cardCount")));
            cashCountLabel.setText(String.valueOf(report.get("cashCount")));

            List<Transaction> transactions = reportService.getTransactionsByDate(datePicker.getValue());
            ObservableList<Transaction> transactionData = FXCollections.observableArrayList();
            transactionData.addAll(transactions);
            transactionsTable.setItems(transactionData);
        } catch (SQLException e) {
            DialogManager.showError("Ошибка", "Не удалось загрузить финансовый отчёт: " + e.getMessage());
        }
    }

    private void loadStockReport() {
        try {
            List<Product> products = reportService.getStockReport();
            ObservableList<Product> productData = FXCollections.observableArrayList();
            productData.addAll(products);
            stockTable.setItems(productData);
        } catch (SQLException e) {
            DialogManager.showError("Ошибка", "Не удалось загрузить остатки: " + e.getMessage());
        }
    }

    @FXML
    private void onRefreshClick() {
        loadAllReports();
    }

    @FXML
    private void onTodayClick() {
        datePicker.setValue(LocalDate.now());
        loadAllReports();
    }
}