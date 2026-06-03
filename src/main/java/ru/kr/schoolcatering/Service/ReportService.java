package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.*;
import ru.kr.schoolcatering.DAO.impl.*;
import ru.kr.schoolcatering.model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;


public class ReportService {

    private final TransactionDao transactionDao;
    private final StudentDao studentDao;
    private final ProductDao productDao;


    public ReportService() {
        this.transactionDao = new TransactionDaoImpl();
        this.studentDao = new StudentDaoImpl();
        this.productDao = new ProductDaoImpl();
    }


    public List<Map<String, Object>> getMealReportByClass(LocalDate date) throws SQLException {
        List<Transaction> transactions = transactionDao.findByDate(date);
        List<Student> allStudents = studentDao.findAll();

        Map<Long, Integer> classTotal = new HashMap<>();
        Map<Long, Integer> classAte = new HashMap<>();
        Map<Long, String> classNames = new HashMap<>();

        for (Student student : allStudents) {
            Long gradeId = student.getGradeId();
            classTotal.put(gradeId, classTotal.getOrDefault(gradeId, 0) + 1);
            classNames.put(gradeId, getClassName(gradeId));
        }

        for (Transaction t : transactions) {
            Long studentId = t.getStudentId();
            Student student = studentDao.findById(studentId).orElse(null);
            if (student != null) {
                Long gradeId = student.getGradeId();
                classAte.put(gradeId, classAte.getOrDefault(gradeId, 0) + 1);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Long gradeId : classTotal.keySet()) {
            Map<String, Object> row = new HashMap<>();
            int total = classTotal.get(gradeId);
            int ate = classAte.getOrDefault(gradeId, 0);
            double percent = total > 0 ? (ate * 100.0 / total) : 0;

            row.put("class", classNames.get(gradeId));
            row.put("ate", ate);
            row.put("total", total);
            row.put("percent", Math.round(percent));

            result.add(row);
        }

        result.sort((a, b) -> ((String) a.get("class")).compareTo((String) b.get("class")));

        return result;
    }



    public List<Transaction> getTransactionsByDate(LocalDate date) throws SQLException {
        return transactionDao.findByDate(date);
    }


    public Map<String, Object> getFinancialReport(LocalDate date) throws SQLException {
        Map<String, Object> report = new HashMap<>();

        Double totalRevenue = transactionDao.getTotalRevenueByDate(date);
        List<Transaction> transactions = transactionDao.findByDate(date);

        int cashCount = 0;
        int cardCount = 0;

        for (Transaction t : transactions) {
            if ("CASH".equals(t.getPaymentMethod())) {
                cashCount++;
            } else {
                cardCount++;
            }
        }

        report.put("date", date);
        report.put("totalRevenue", totalRevenue);
        report.put("totalTransactions", transactions.size());
        report.put("cashCount", cashCount);
        report.put("cardCount", cardCount);

        return report;
    }


    public List<Product> getStockReport() throws SQLException {
        return productDao.findAll();
    }


    private String getClassName(Long gradeId) {
        try {
            GradeDao gradeDao = new GradeDaoImpl();
            Optional<Grade> grade = gradeDao.findById(gradeId);
            if (grade.isPresent()) {
                return grade.get().getGradeName();
            } else {
                return "Неизвестно";
            }
        } catch (SQLException e) {
            return "Ошибка";
        }
    }
}