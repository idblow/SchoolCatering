package ru.kr.schoolcatering.controller;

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
import ru.kr.schoolcatering.model.Menu;
import ru.kr.schoolcatering.model.MealType;
import ru.kr.schoolcatering.model.Dish;
import ru.kr.schoolcatering.model.Staff;
import ru.kr.schoolcatering.Service.MenuService;
import ru.kr.schoolcatering.Service.MealTypeService;
import ru.kr.schoolcatering.Service.DishService;
import ru.kr.schoolcatering.Service.StaffService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MenuController {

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
    private TableView<Menu> menuTable;
    @FXML
    private TableColumn<Menu, String> dataCol;
    @FXML
    private TableColumn<Menu, String> typeCol;
    @FXML
    private TableColumn<Menu, String> nameCol;
    @FXML
    private TableColumn<Menu, String> staffCol;
    @FXML
    private TableColumn<Menu, Number> quantityCol;
    @FXML
    private DatePicker searchPick;

    private final MenuService menuService = new MenuService();
    private final MealTypeService mealTypeService = new MealTypeService();
    private final DishService dishService = new DishService();
    private final StaffService staffService = new StaffService();

    private final Map<Long, String> dishCache = new HashMap<>();
    private final Map<Long, String> mealTypeCache = new HashMap<>();
    private final Map<Long, String> staffCache = new HashMap<>();

    private ObservableList<Menu> menuList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        dataCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMenuDate().toString()));
        typeCol.setCellValueFactory(cellData -> new SimpleStringProperty(getMealTypeName(cellData.getValue().getMealTypeId())));
        nameCol.setCellValueFactory(cellData -> new SimpleStringProperty(getDishName(cellData.getValue().getDishId())));
        staffCol.setCellValueFactory(cellData -> new SimpleStringProperty(getStaffName(cellData.getValue().getStaffId())));
        quantityCol.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getPlannedQuantity()));
        updateTexts();
        loadData();
    }
    public void updateTexts() {
        titleLabel.setText(LocaleManager.getString("menu.title"));
        addButton.setText(LocaleManager.getString("menu.add"));
        editButton.setText(LocaleManager.getString("menu.edit"));
        deleteButton.setText(LocaleManager.getString("menu.delete"));
        searchButton.setText(LocaleManager.getString("menu.search"));
        dataCol.setText(LocaleManager.getString("menu.date"));
        typeCol.setText(LocaleManager.getString("menu.meal_type"));
        nameCol.setText(LocaleManager.getString("menu.dish"));
        staffCol.setText(LocaleManager.getString("menu.staff"));
        quantityCol.setText(LocaleManager.getString("menu.quantity"));
    }

    private void loadData() {
        try {
            List<Menu> menus = menuService.getAllMenus();
            menuList.setAll(menus);
            menuTable.setItems(menuList);
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("menu.load_error") + e.getMessage());
            e.printStackTrace();
        }
    }

    private String getDishName(Long dishId) {
        if (dishCache.containsKey(dishId)) {
            return dishCache.get(dishId);
        }
        try {
            Dish dish = dishService.getDishById(dishId).orElse(null);
            String name = dish != null ? dish.getNameDish() : "?";
            dishCache.put(dishId, name);
            return name;
        } catch (SQLException e) {
            return "Ошибка";
        }
    }

    private String getMealTypeName(Long mealTypeId) {
        if (mealTypeCache.containsKey(mealTypeId)) {
            return mealTypeCache.get(mealTypeId);
        }
        try {
            Optional<MealType> mealType = mealTypeService.getMealTypeById(mealTypeId);
            String name = mealType.isPresent() ? mealType.get().getTypeName() : "?";
            mealTypeCache.put(mealTypeId, name);
            return name;
        } catch (SQLException e) {
            return "Ошибка";
        }
    }

    private String getStaffName(Long staffId) {
        if (staffCache.containsKey(staffId)) {
            return staffCache.get(staffId);
        }
        try {
            Staff staff = staffService.getStaffById(staffId).orElse(null);
            String name = staff != null ? staff.getLastName() + " " + staff.getFirstName() : "?";
            staffCache.put(staffId, name);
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
        Menu selected = menuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("menu.select_edit"));
            return;
        }
        openForm(selected);
    }

    @FXML
    private void onDeleteClick() {
        Menu selected = menuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogManager.showWarning(LocaleManager.getString("menu.select_delete"));
            return;
        }

        if (DialogManager.showConfirmation(LocaleManager.getString("menu.delete_confirm"))) {
            try {
                menuService.deleteMenuItem(selected.getMenuId());
                loadData();
                DialogManager.showInfo(LocaleManager.getString("menu.deleted"));
            } catch (SQLException e) {
                DialogManager.showError(LocaleManager.getString("menu.delete_error") + e.getMessage());
            }
        }
    }

    @FXML
    private void onSearchClick() {
        String searchText = searchPick.getValue().toString();
        if (searchText.isEmpty()) {
            loadData();
            return;
        }

        try {
            List<Menu> allMenus = menuService.getAllMenus();
            List<Menu> filtered = allMenus.stream()
                    .filter(m -> m.getMenuDate().toString().contains(searchText))
                    .toList();
            menuList.setAll(filtered);
            menuTable.setItems(menuList);
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("menu.search_error") + e.getMessage());
        }
    }

        private void openForm(Menu menu) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kr/schoolcatering/menu_form.fxml"));
                Parent root = loader.load();

                MenuFormController controller = loader.getController();
                controller.setMenu(menu);

                Stage stage = new Stage();
                stage.setTitle(menu == null ? LocaleManager.getString("menu.add") : LocaleManager.getString("menu.edit"));
                stage.setScene(new Scene(root, 400, 450));
                stage.setResizable(false);
                stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
                stage.initOwner(menuTable.getScene().getWindow());
                stage.showAndWait();

                loadData();

            } catch (IOException e) {
                DialogManager.showError(LocaleManager.getString("menu.save_error") + e.getMessage());
            }
        }

}