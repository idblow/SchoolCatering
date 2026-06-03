package ru.kr.schoolcatering.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.kr.schoolcatering.model.Dish;
import ru.kr.schoolcatering.model.MealType;
import ru.kr.schoolcatering.model.Menu;
import ru.kr.schoolcatering.model.Staff;
import ru.kr.schoolcatering.Service.*;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.sql.SQLException;
import java.util.Optional;

public class MenuFormController {

    @FXML
    private Label titleLabel;
    @FXML
    private Label dishLabel;
    @FXML
    private Label mealTypeLabel;
    @FXML
    private Label staffLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private Label quantityLabel;

    @FXML
    private ComboBox<Dish> dishCB;
    @FXML
    private ComboBox<MealType> typeCB;
    @FXML
    private ComboBox<Staff> staffCB;
    @FXML
    private TextField quantityTF;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;
    @FXML
    private TextField nameTF;
    @FXML
    private DatePicker dataPick;



    private final DishService dishService = new DishService();
    private final MealTypeService mealTypeService = new MealTypeService();
    private final StaffService staffService = new StaffService();
    private final MenuService menuService = new MenuService();

    private Menu editingMenu;

    @FXML
    public void initialize() {
        loadMealTypes();
        loadStaff();
        updateTexts();
    }
    public void updateTexts() {
        if (titleLabel != null) {
            titleLabel.setText(editingMenu == null ?
                    LocaleManager.getString("menu.add") : LocaleManager.getString("menu.edit"));
        }

        dishLabel.setText(LocaleManager.getString("menu.dish"));
        mealTypeLabel.setText(LocaleManager.getString("menu.meal_type"));
        staffLabel.setText(LocaleManager.getString("menu.staff"));
        dateLabel.setText(LocaleManager.getString("menu.date"));
        quantityLabel.setText(LocaleManager.getString("menu.quantity"));

        saveButton.setText(LocaleManager.getString("button.add"));
        cancelButton.setText(LocaleManager.getString("button.cancel"));
    }

    private void loadMealTypes() {
        try {
            typeCB.getItems().addAll(mealTypeService.getAllMealTypes());
            typeCB.setCellFactory(lv -> new javafx.scene.control.ListCell<MealType>() {
                @Override
                protected void updateItem(MealType item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getTypeName());
                }
            });
            typeCB.setButtonCell(new javafx.scene.control.ListCell<MealType>() {
                @Override
                protected void updateItem(MealType item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getTypeName());
                }
            });
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("common.error"),
                    "Не удалось загрузить блюда: " + e.getMessage());
        }
    }

    private void loadStaff() {
        try {
            staffCB.getItems().addAll(staffService.getAllStaff());
            staffCB.setCellFactory(lv -> new javafx.scene.control.ListCell<Staff>() {
                @Override
                protected void updateItem(Staff item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getLastName() + " " + item.getFirstName());
                }
            });
            staffCB.setButtonCell(new javafx.scene.control.ListCell<Staff>() {
                @Override
                protected void updateItem(Staff item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getLastName() + " " + item.getFirstName());
                }
            });
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("common.error"),
                    "Не удалось загрузить сотрудников: " + e.getMessage());
        }
    }

    public void setMenu(Menu menu) {
        this.editingMenu = menu;
        if (menu != null) {
            try {
                Optional<Dish> dish = dishService.getDishById(menu.getDishId());
                nameTF.setText(dish.map(Dish::getNameDish).orElse(""));
            } catch (SQLException e) {
                e.printStackTrace();
            }

            for (MealType mt : typeCB.getItems()) {
                if (mt.getMealTypeId().equals(menu.getMealTypeId())) {
                    typeCB.setValue(mt);
                    break;
                }
            }

            for (Staff s : staffCB.getItems()) {
                if (s.getStaffId().equals(menu.getStaffId())) {
                    staffCB.setValue(s);
                    break;
                }
            }

            dataPick.setValue(menu.getMenuDate());
            quantityTF.setText(String.valueOf(menu.getPlannedQuantity()));
        }
    }

    @FXML
    private void onSaveClick() {
        if (nameTF.getText().trim().isEmpty()) {
            DialogManager.showWarning(LocaleManager.getString("menu.dish_required"));
            return;
        }
        if (typeCB.getValue() == null) {
            DialogManager.showWarning(LocaleManager.getString("menu.meal_type_required"));
            return;
        }
        if (staffCB.getValue() == null) {
            DialogManager.showWarning(LocaleManager.getString("menu.staff_required"));
            return;
        }
        if (dataPick.getValue() == null) {
            DialogManager.showWarning(LocaleManager.getString("menu.date_required"));
            return;
        }
        if (quantityTF.getText().trim().isEmpty()) {
            DialogManager.showWarning(LocaleManager.getString("menu.quantity_required"));
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityTF.getText().trim());
            if (quantity <= 0) {
                DialogManager.showWarning(LocaleManager.getString("menu.quantity_positive"));
                return;
            }

            Optional<Dish> existingDish = dishService.getDishByName(nameTF.getText().trim());
            Long dishId;

            if (existingDish.isPresent()) {
                dishId = existingDish.get().getDishId();
            } else {
                Dish newDish = new Dish();
                newDish.setNameDish(nameTF.getText().trim());
                newDish.setPrice(0.0);
                newDish.setWeight(0);
                newDish.setCalories(0);
                newDish.setProtein(0.0);
                newDish.setFat(0.0);
                newDish.setCarbs(0.0);
                dishId = dishService.addDish(newDish);
            }

            Menu menu = new Menu();
            menu.setDishId(dishId);
            menu.setMealTypeId(typeCB.getValue().getMealTypeId());
            menu.setStaffId(staffCB.getValue().getStaffId());
            menu.setMenuDate(dataPick.getValue());
            menu.setPlannedQuantity(quantity);

            if (editingMenu == null) {
                menuService.addMenu(menu);
                DialogManager.showInfo(LocaleManager.getString("menu.add_success"));
            } else {
                menu.setMenuId(editingMenu.getMenuId());
                menuService.updateMenu(menu);
                DialogManager.showInfo(LocaleManager.getString("menu.edit_success"));
            }

            Stage stage = (Stage) nameTF.getScene().getWindow();
            stage.close();

        } catch (NumberFormatException e) {
            DialogManager.showWarning(LocaleManager.getString("common.invalid_number"));
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("common.error"),
                    "Не удалось сохранить: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelClick() {
        Stage stage = (Stage) nameTF.getScene().getWindow();
        stage.close();
    }
}