package ru.kr.schoolcatering.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ru.kr.schoolcatering.model.Dish;
import ru.kr.schoolcatering.model.Menu;
import ru.kr.schoolcatering.model.Student;
import ru.kr.schoolcatering.Service.*;
import ru.kr.schoolcatering.tools.DialogManager;
import ru.kr.schoolcatering.tools.LocaleManager;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class SaleController {
    @FXML
    private Button cardButton;
    @FXML
    private Button cashButton;
    @FXML
    private Button clearButton;
    @FXML
    private Label searchLabel;
    @FXML
    private Button searchButton;
    @FXML
    private Label studentTitleLabel;
    @FXML
    private Label classTitleLabel;
    @FXML
    private Label balanceTitleLabel;
    @FXML
    private Label menuTitleLabel;
    @FXML
    private Label breakfastLabel;
    @FXML
    private Label lunchLabel;
    @FXML
    private Label cartTitleLabel;
    @FXML
    private TextField searchTF;
    @FXML
    private ListView<Student> searchResults;
    @FXML
    private Label studentLabel;
    @FXML
    private Label gradeLabel;
    @FXML
    private Label balanceLabel;
    @FXML
    private ListView<Dish> breakfastList;
    @FXML
    private ListView<Dish> lunchList;
    @FXML
    private ListView<Dish> cartList;
    @FXML
    private Label totalLabel;

    private final StudentService studentService = new StudentService();
    private final MenuService menuService = new MenuService();
    private final TransactionService transactionService = new TransactionService();
    private final AccountService accountService = new AccountService();
    private final GradeService gradeService = new GradeService();
    private final DishService dishService = new DishService();
    private final MealTypeService mealTypeService = new MealTypeService();

    private Student currentStudent;
    private ObservableList<Dish> cartItems = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        updateTexts();
        searchResults.setCellFactory(lv -> new ListCell<Student>() {
            @Override
            protected void updateItem(Student item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getLastName() + " " + item.getFirstName() + " (" + getGradeName(item.getGradeId()) + ")");
                }
            }
        });

        searchResults.setOnMouseClicked(event -> {
            Student selected = searchResults.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selectStudent(selected);
                searchResults.setVisible(false);
                searchResults.setManaged(false);
                searchTF.clear();
            }
        });

        breakfastList.setCellFactory(lv -> new ListCell<Dish>() {
            @Override
            protected void updateItem(Dish item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNameDish() + " - " + item.getPrice() + " ₽");
                }
            }
        });

        lunchList.setCellFactory(lv -> new ListCell<Dish>() {
            @Override
            protected void updateItem(Dish item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNameDish() + " - " + item.getPrice() + " ₽");
                }
            }
        });

        cartList.setCellFactory(lv -> new ListCell<Dish>() {
            @Override
            protected void updateItem(Dish item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNameDish() + " - " + item.getPrice() + " ₽");
                }
            }
        });

        breakfastList.setOnMouseClicked(event -> {
            Dish selected = breakfastList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                addToCart(selected);
            }
        });

        lunchList.setOnMouseClicked(event -> {
            Dish selected = lunchList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                addToCart(selected);
            }
        });

        cartList.setItems(cartItems);

        loadTodayMenu();
    }

    public void updateTexts() {
        searchLabel.setText(LocaleManager.getString("sale.student_search") + ":");
        searchButton.setText(LocaleManager.getString("sale.search"));
        studentTitleLabel.setText(LocaleManager.getString("sale.student") + ":");
        classTitleLabel.setText(LocaleManager.getString("sale.class") + ":");
        balanceTitleLabel.setText(LocaleManager.getString("sale.balance") + ":");
        menuTitleLabel.setText(LocaleManager.getString("sale.title"));
        breakfastLabel.setText(LocaleManager.getString("sale.breakfast"));
        lunchLabel.setText(LocaleManager.getString("sale.lunch"));
        cartTitleLabel.setText(LocaleManager.getString("sale.cart"));
        cardButton.setText(LocaleManager.getString("sale.pay_card"));
        cashButton.setText(LocaleManager.getString("sale.pay_cash"));
        clearButton.setText(LocaleManager.getString("sale.clear"));
        totalLabel.setText(LocaleManager.getString("sale.total"));

        searchResults.setVisible(false);
        searchResults.setManaged(false);
        cartList.setItems(cartItems);
    }

    private String getGradeName(Long gradeId) {
        try {
            return gradeService.getGradeNameById(gradeId);
        } catch (SQLException e) {
            return "?";
        }
    }

    private void loadTodayMenu() {
        LocalDate today = LocalDate.now();
        try {
            Long breakfastTypeId = getMealTypeId("Завтрак");
            Long lunchTypeId = getMealTypeId("Обед");

            if (breakfastTypeId != null) {
                List<Menu> breakfastMenus = menuService.getMenuByDateAndMealType(today, breakfastTypeId);
                ObservableList<Dish> breakfastDishes = FXCollections.observableArrayList();
                for (Menu m : breakfastMenus) {
                    dishService.getDishById(m.getDishId()).ifPresent(breakfastDishes::add);
                }
                breakfastList.setItems(breakfastDishes);
            }

            if (lunchTypeId != null) {
                List<Menu> lunchMenus = menuService.getMenuByDateAndMealType(today, lunchTypeId);
                ObservableList<Dish> lunchDishes = FXCollections.observableArrayList();
                for (Menu m : lunchMenus) {
                    dishService.getDishById(m.getDishId()).ifPresent(lunchDishes::add);
                }
                lunchList.setItems(lunchDishes);
            }

            if (breakfastList.getItems().isEmpty() && lunchList.getItems().isEmpty()) {
                DialogManager.showWarning("Внимание", "На сегодня меню не составлено");
            }

        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("sale.load_menu_error") + ": " + e.getMessage());
        }
    }

    private Long getMealTypeId(String typeName) {
        try {
            return mealTypeService.getMealTypeByName(typeName)
                    .map(mt -> mt.getMealTypeId())
                    .orElse(null);
        } catch (SQLException e) {
            return null;
        }
    }

    @FXML
    private void onSearchClick() {
        String searchText = searchTF.getText().trim();
        if (searchText.isEmpty()) {
            searchResults.setVisible(false);
            searchResults.setManaged(false);
            return;
        }

        try {
            List<Student> students = studentService.searchByLastName(searchText);
            if (students.isEmpty()) {
                DialogManager.showInfo(LocaleManager.getString("sale.student_not_found"));
                searchResults.setVisible(false);
                searchResults.setManaged(false);
                return;
            }

            ObservableList<Student> studentList = FXCollections.observableArrayList();
            studentList.addAll(students);
            searchResults.setItems(studentList);
            searchResults.setVisible(true);
            searchResults.setManaged(true);

        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("common.error") + ": " + e.getMessage());
        }
    }

    private void selectStudent(Student student) {
        this.currentStudent = student;
        studentLabel.setText(student.getLastName() + " " + student.getFirstName());

        try {
            String gradeName = gradeService.getGradeNameById(student.getGradeId());
            gradeLabel.setText(gradeName);

            double balance = accountService.getBalance(student.getStudentId());
            balanceLabel.setText(String.format("%.2f ₽", balance));
        } catch (SQLException e) {
            gradeLabel.setText("?");
            balanceLabel.setText("?");
        }
    }

    private void addToCart(Dish dish) {
        boolean exists = cartItems.stream().anyMatch(d -> d.getDishId().equals(dish.getDishId()));
        if (exists) {
            DialogManager.showWarning(LocaleManager.getString("sale.dish_exists"));
            return;
        }
        cartItems.add(dish);
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (Dish d : cartItems) {
            total += d.getPrice().doubleValue();
        }
        totalLabel.setText(String.format("Итого: %.2f ₽", total));
    }

    @FXML
    private void onClearCart() {
        cartItems.clear();
        updateTotal();
    }

    @FXML
    private void onCardPayment() {
        processPayment("CARD");
    }

    @FXML
    private void onCashPayment() {
        processPayment("CASH");
    }

    private void processPayment(String method) {
        if (currentStudent == null) {
            DialogManager.showWarning(LocaleManager.getString("sale.select_student"));
            return;
        }
        if (cartItems.isEmpty()) {
            DialogManager.showWarning(LocaleManager.getString("sale.cart_empty"));
            return;
        }

        try {
            double total = 0;
            for (Dish d : cartItems) {
                total += d.getPrice().doubleValue();
            }

            if ("CARD".equals(method)) {
                double balance = accountService.getBalance(currentStudent.getStudentId());
                if (balance < total) {
                    DialogManager.showWarning(LocaleManager.getString("sale.insufficient_funds"));
                    return;
                }
            }

            for (Dish dish : cartItems) {
                transactionService.processSale(
                        currentStudent.getStudentId(),
                        dish.getDishId(),
                        method
                );
            }

            double newBalance = accountService.getBalance(currentStudent.getStudentId());
            balanceLabel.setText(String.format("%.2f ₽", newBalance));

            onClearCart();

            DialogManager.showInfo(LocaleManager.getString("sale.payment_success"));

        } catch (SQLException e) {
            DialogManager.showError(LocaleManager.getString("sale.payment_error") + ": " + e.getMessage());
        }
    }
}