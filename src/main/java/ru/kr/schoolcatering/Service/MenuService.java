package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.MenuDao;
import ru.kr.schoolcatering.DAO.impl.MenuDaoImpl;
import ru.kr.schoolcatering.model.Menu;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MenuService {

    private final MenuDao menuDao;

    public MenuService() {
        this.menuDao = new MenuDaoImpl();
    }

    public Long addMenu(Menu menu) throws SQLException {
        validateMenu(menu);
        return menuDao.insert(menu);
    }

    public void updateMenu(Menu menu) throws SQLException {
        if (menu.getMenuId() == null) {
            throw new IllegalArgumentException("ID null");
        }
        validateMenu(menu);
        menuDao.update(menu);
    }


    public void deleteMenuItem(Long menuId) throws SQLException {
        if (menuId == null) {
            throw new IllegalArgumentException("ID null");
        }
        menuDao.delete(menuId);
    }


    public List<Menu> getAllMenus() throws SQLException {
        return menuDao.findAll();
    }

    public List<Menu> getMenuByDateAndMealType(LocalDate date, Long mealTypeId) throws SQLException {
        return menuDao.findByDateAndMealType(date, mealTypeId);
    }


    private void validateMenu(Menu menu) {
        if (menu.getMenuDate() == null) {
            throw new IllegalArgumentException("Дата меню не может быть null");
        }
        if (menu.getMealTypeId() == null) {
            throw new IllegalArgumentException("Тип приема пищи не может быть null");
        }
        if (menu.getDishId() == null) {
            throw new IllegalArgumentException("Блюдо не может быть null");
        }
        if (menu.getStaffId() == null) {
            throw new IllegalArgumentException("ID сотрудника не может быть null");
        }
        if (menu.getPlannedQuantity() == null || menu.getPlannedQuantity() < 0) {
            throw new IllegalArgumentException("Плановое количество не может быть отрицательным");
        }
    }
}