package ru.kr.schoolcatering.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.kr.schoolcatering.model.Dish;
import ru.kr.schoolcatering.Service.DishService;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.sql.SQLException;

public class DishesFormController {
    public Label nameLabel;
    @FXML
    private Button addButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Label titleLabel;
    @FXML
    private Label weightLabel;
    @FXML
    private Label caloriesLabel;
    @FXML
    private Label proteinLabel;
    @FXML
    private Label fatLabel;
    @FXML
    private Label carbsLabel;
    @FXML
    private Label priceLabel;
    @FXML
    private TextField nameTF;
    @FXML
    private TextField weightTF;
    @FXML
    private TextField caloriesTF;
    @FXML
    private TextField proteinTF;
    @FXML
    private TextField fatTF;
    @FXML
    private TextField carbsTF;
    @FXML
    private TextField priceTF;

    private final DishService dishService = new DishService();
    private Dish editingDish;

    @FXML
    public void initialize() {
        updateTexts();
    }

    public void setDish(Dish dish) {
        this.editingDish = dish;
        if (dish != null) {
            nameTF.setText(dish.getNameDish());
            weightTF.setText(String.valueOf(dish.getWeight()));
            caloriesTF.setText(String.valueOf(dish.getCalories()));
            proteinTF.setText(String.valueOf(dish.getProtein()));
            fatTF.setText(String.valueOf(dish.getFat()));
            carbsTF.setText(String.valueOf(dish.getCarbs()));
            priceTF.setText(String.valueOf(dish.getPrice()));
        }
    }

    public void updateTexts() {
        if (titleLabel != null) {
            titleLabel.setText(editingDish == null ?
                    LocaleManager.getString("dish.add") : LocaleManager.getString("dish.edit"));
        }

        nameLabel.setText(LocaleManager.getString("dish.name"));
        weightLabel.setText(LocaleManager.getString("dish.weight"));
        caloriesLabel.setText(LocaleManager.getString("dish.calories"));
        proteinLabel.setText(LocaleManager.getString("dish.protein"));
        fatLabel.setText(LocaleManager.getString("dish.fat"));
        carbsLabel.setText(LocaleManager.getString("dish.carbs"));
        priceLabel.setText(LocaleManager.getString("dish.price"));

        addButton.setText(LocaleManager.getString("button.add"));
        cancelButton.setText(LocaleManager.getString("button.cancel"));
    }

    @FXML
    private void onSaveClick() {
        if (nameTF.getText().trim().isEmpty()) {
            DialogManager.showWarning(LocaleManager.getString("dish.name_required"));
            return;
        }
        if (priceTF.getText().trim().isEmpty()) {
            DialogManager.showWarning(LocaleManager.getString("dish.price_required"));
            return;
        }

        try {
            Dish dish = new Dish();
            dish.setNameDish(nameTF.getText().trim());

            if (!weightTF.getText().trim().isEmpty()) {
                dish.setWeight(Integer.parseInt(weightTF.getText().trim()));
            }
            if (!caloriesTF.getText().trim().isEmpty()) {
                dish.setCalories(Integer.parseInt(caloriesTF.getText().trim()));
            }
            if (!proteinTF.getText().trim().isEmpty()) {
                dish.setProtein(Double.valueOf(proteinTF.getText().trim()));
            }
            if (!fatTF.getText().trim().isEmpty()) {
                dish.setFat(Double.valueOf(fatTF.getText().trim()));
            }
            if (!carbsTF.getText().trim().isEmpty()) {
                dish.setCarbs(Double.valueOf(carbsTF.getText().trim()));
            }
            dish.setPrice(Double.valueOf(priceTF.getText().trim()));

            if (editingDish == null) {
                dishService.addDish(dish);
                DialogManager.showInfo(LocaleManager.getString("dish.add_success"));
            } else {
                dish.setDishId(editingDish.getDishId());
                dishService.updateDish(dish);
                DialogManager.showInfo(LocaleManager.getString("dish.edit_success"));
            }

            Stage stage = (Stage) nameTF.getScene().getWindow();
            stage.close();

        } catch (NumberFormatException e) {
            DialogManager.showWarning(LocaleManager.getString("common.invalid_number"));
        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("dish.save_error") + e.getMessage());
        }
    }

    @FXML
    private void onCancelClick() {
        Stage stage = (Stage) nameTF.getScene().getWindow();
        stage.close();
    }
}