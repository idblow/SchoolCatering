package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.MealTypeDao;
import ru.kr.schoolcatering.DAO.impl.MealTypeDaoImpl;
import ru.kr.schoolcatering.model.MealType;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MealTypeService {

    private final MealTypeDao mealTypeDao;

    public MealTypeService() {
        this.mealTypeDao = new MealTypeDaoImpl();
    }

    public List<MealType> getAllMealTypes() throws SQLException {
        return mealTypeDao.findAll();
    }

    public Optional<MealType> getMealTypeById(Long mealTypeId) throws SQLException {
        return mealTypeDao.findById(mealTypeId);
    }

    public Optional<MealType> getMealTypeByName(String name) throws SQLException {
        return mealTypeDao.findByTypeName(name);
    }

}