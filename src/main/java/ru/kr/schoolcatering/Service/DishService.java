package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.DishDao;
import ru.kr.schoolcatering.DAO.impl.DishDaoImpl;
import ru.kr.schoolcatering.model.Dish;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DishService {
    private final DishDao dishDao;

    public DishService() {
        this.dishDao = new DishDaoImpl();
    }

    public Long addDish(Dish dish) throws SQLException {
        validateDish(dish);
        return dishDao.insert(dish);
    }

    public void updateDish(Dish dish) throws SQLException {
        if (dish.getDishId() == null) {
            throw new IllegalArgumentException("ID null");
        }
        validateDish(dish);
        dishDao.update(dish);
    }

    public void deleteDish(Long dishId) throws SQLException {
        if (dishId == null) {
            throw new IllegalArgumentException("ID null");
        }
        dishDao.delete(dishId);
    }

    public Optional<Dish> getDishById(Long dishId) throws SQLException {
        return dishDao.findById(dishId);
    }


    public List<Dish> getAllDishes() throws SQLException {
        return dishDao.findAll();
    }

    public List<Dish> searchByName(String name) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            return getAllDishes();
        }
        List<Dish> allDishes = getAllDishes();
        return allDishes.stream()
                .filter(dish -> dish.getNameDish().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }

    public Optional<Dish> getDishByName(String name) throws SQLException {
        return dishDao.findByExactName(name);
    }


    private void validateDish(Dish dish) {
        if (dish.getNameDish() == null || dish.getNameDish().trim().isEmpty()) {
            throw new IllegalArgumentException("Название блюда не может быть пустым");
        }
        if (dish.getPrice() == null || dish.getPrice() < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
    }
}