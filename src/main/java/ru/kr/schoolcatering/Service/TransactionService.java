package ru.kr.schoolcatering.Service;
import ru.kr.schoolcatering.DAO.TransactionDao;
import ru.kr.schoolcatering.DAO.impl.TransactionDaoImpl;
import ru.kr.schoolcatering.model.Dish;
import ru.kr.schoolcatering.model.Transaction;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

public class TransactionService {

    private final TransactionDao transactionDao;
    private final DishService dishService;

    public TransactionService() {
        this.transactionDao = new TransactionDaoImpl();
        this.dishService = new DishService();
    }

    public void processSale(Long studentId, Long dishId, String paymentMethod) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setStudentId(studentId);
        transaction.setDishId(dishId);
        transaction.setSaleDate(LocalDate.now());
        transaction.setSaleTime(LocalTime.now());
        transaction.setPaymentMethod(paymentMethod);

        Optional<Dish> dish = dishService.getDishById(dishId);
        if (dish.isPresent()) {
            transaction.setTotalSumm(dish.get().getPrice());
        } else {
            throw new SQLException("Блюдо не найдено");
        }

        transactionDao.insert(transaction);
    }

}