package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.GradeDao;
import ru.kr.schoolcatering.DAO.impl.GradeDaoImpl;
import ru.kr.schoolcatering.model.Grade;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class GradeService {

    private final GradeDao gradeDao;

    public GradeService() {
        this.gradeDao = new GradeDaoImpl();
    }

    public String getGradeNameById(Long gradeId) throws SQLException {
        Optional<Grade> grade = gradeDao.findById(gradeId);
        if (grade.isPresent()) {
            return grade.get().getGradeName();
        } else {
            return "?";
        }
    }

    public List<Grade> getAllGrades() throws SQLException {
        return gradeDao.findAll();
    }
}