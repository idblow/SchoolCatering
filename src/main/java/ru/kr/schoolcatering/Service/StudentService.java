package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.StudentDao;
import ru.kr.schoolcatering.DAO.impl.StudentDaoImpl;
import ru.kr.schoolcatering.model.Student;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class StudentService {

    private final StudentDao studentDao;

    public StudentService() {
        this.studentDao = new StudentDaoImpl();
    }

    public Long addStudent(Student student) throws SQLException {
        validateStudent(student);
        return studentDao.insert(student);
    }

    public void updateStudent(Student student) throws SQLException {
        if (student.getStudentId() == null) {
            throw new IllegalArgumentException("ID null");
        }
        validateStudent(student);
        studentDao.update(student);
    }

    public void deleteStudent(Long studentId) throws SQLException {
        if (studentId == null) {
            throw new IllegalArgumentException("ID null");
        }
        studentDao.delete(studentId);
    }

    public Optional<Student> getStudentById(Long studentId) throws SQLException {
        return studentDao.findById(studentId);
    }

    public List<Student> getAllStudents() throws SQLException {
        return studentDao.findAll();
    }

    public List<Student> searchByLastName(String lastName) throws SQLException {
        if (lastName == null || lastName.trim().isEmpty()) {
            return getAllStudents();
        }
        return studentDao.findByLastName(lastName);
    }

    private void validateStudent(Student student) {
        if (student.getLastName() == null || student.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Фамилия не может быть пустой");
        }
        if (student.getFirstName() == null || student.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        if (student.getGradeId() == null) {
            throw new IllegalArgumentException("Класс не может быть пустым");
        }
        if (student.getBirthDate() == null) {
            throw new IllegalArgumentException("Дата рождения не может быть пустой");
        }
    }
}