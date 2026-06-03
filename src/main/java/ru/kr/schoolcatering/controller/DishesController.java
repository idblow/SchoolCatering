package ru.kr.schoolcatering.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.kr.schoolcatering.model.Dish;
import ru.kr.schoolcatering.Service.DishService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class DishesController {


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
    private TableView<Dish> dishesTable;
    @FXML
    private TableColumn<Dish, String> NameCol;
    @FXML
    private TableColumn<Dish, Number> WeightCol;
    @FXML
    private TableColumn<Dish, Number> CaloriesCol;
    @FXML
    private TableColumn<Dish, Number> ProteinCol;
    @FXML
    private TableColumn<Dish, Number> FatCol;
    @FXML
    private TableColumn<Dish, Number> CarbsCol;
    @FXML
    private TableColumn<Dish, Number> PriceCol;
    @FXML
    private TextField searchTF;

    private final DishService dishService = new DishService();
    private ObservableList<Dish> dishList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        NameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNameDish()));
        WeightCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getWeight()));
        CaloriesCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getCalories()));
        ProteinCol.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getProtein()));
        FatCol.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getFat()));
        CarbsCol.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getCarbs()));
        PriceCol.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getPrice()));
        updateTexts();
        try {
            loadData();
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("dish.load_error"));
        }
    }

    public void updateTexts() {
        titleLabel.setText(LocaleManager.getString("dish.title"));
        addButton.setText(LocaleManager.getString("dish.add"));
        editButton.setText(LocaleManager.getString("dish.edit"));
        deleteButton.setText(LocaleManager.getString("dish.delete"));
        searchButton.setText(LocaleManager.getString("dish.search"));
        searchTF.setPromptText(LocaleManager.getString("dish.enter_name"));

        NameCol.setText(LocaleManager.getString("dish.name"));
        WeightCol.setText(LocaleManager.getString("dish.weight"));
        CaloriesCol.setText(LocaleManager.getString("dish.calories"));
        ProteinCol.setText(LocaleManager.getString("dish.protein"));
        FatCol.setText(LocaleManager.getString("dish.fat"));
        CarbsCol.setText(LocaleManager.getString("dish.carbs"));
        PriceCol.setText(LocaleManager.getString("dish.price"));
    }
    private void loadData() throws SQLException {
        List<Dish> dishes = dishService.getAllDishes();
        dishList.setAll(dishes);
        dishesTable.setItems(dishList);
    }

    @FXML
    private void onAddClick() {
        try {
            openForm(null);
        } catch (IOException | SQLException e) {
            DialogManager.showError("Ошибка", "Не удалось открыть форму: " + e.getMessage());
        }
    }

    @FXML
    private void onEditClick() {
        Dish selected = dishesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("dish.select_edit"));
            return;
        }
        try {
            openForm(selected);
        } catch (IOException | SQLException e) {
            DialogManager.showError("Ошибка", "Не удалось открыть форму: " + e.getMessage());
        }
    }

    @FXML
    private void onDeleteClick() {
        Dish selected = dishesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("dish.select_delete"));
            return;
        }

        if (DialogManager.showConfirmation(LocaleManager.getString("dish.delete_confirm"))) {
            try {
                dishService.deleteDish(selected.getDishId());
                loadData();
                DialogManager.showInfo(LocaleManager.getString("dish.deleted"));
            } catch (SQLException e) {
                DialogManager.showError(LocaleManager.getString("dish.delete_error") + e.getMessage());
            }
        }
    }

    @FXML
    private void onSearchClick() {
        String searchText = searchTF.getText();
        if (searchText == null || searchText.trim().isEmpty()) {
            try {
                loadData();
            } catch (SQLException e) {
                DialogManager.showError(LocaleManager.getString("dish.load_error"));
            }
            return;
        }

        try {
            List<Dish> dishes = dishService.searchByName(searchText.trim());
            if (dishes == null || dishes.isEmpty()) {
                DialogManager.showInfo("Результат", "Блюда не найдены");
                dishList.clear();
                dishesTable.setItems(dishList);
            } else {
                dishList.setAll(dishes);
                dishesTable.setItems(dishList);
            }
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("dish.search_error"));
        }
    }

    private void openForm(Dish dish) throws IOException, SQLException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kr/schoolcatering/dishes_form.fxml"));
        Parent root = loader.load();

        DishesFormController controller = loader.getController();
        controller.setDish(dish);

        Stage stage = new Stage();
        stage.setTitle(dish == null ? LocaleManager.getString("dish.add") : LocaleManager.getString("dish.edit"));
        stage.setScene(new Scene(root, 450, 500));
        stage.setResizable(false);
        stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
        stage.initOwner(dishesTable.getScene().getWindow());
        stage.showAndWait();

        loadData();
    }
}