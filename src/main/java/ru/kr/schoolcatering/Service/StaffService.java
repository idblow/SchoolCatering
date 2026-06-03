package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.StaffDao;
import ru.kr.schoolcatering.DAO.impl.StaffDaoImpl;
import ru.kr.schoolcatering.model.Staff;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class StaffService {

    private final StaffDao staffDao;

    public StaffService() {
        this.staffDao = new StaffDaoImpl();
    }

    public Long addStaff(Staff staff) throws SQLException {
        validateStaff(staff);
        return staffDao.insert(staff);
    }

    public void updateStaff(Staff staff) throws SQLException {
        if (staff.getStaffId() == null) {
            throw new IllegalArgumentException("ID сотрудника не может быть null");
        }
        validateStaff(staff);
        staffDao.update(staff);
    }

    public void deleteStaff(Long staffId) throws SQLException {
        if (staffId == null) {
            throw new IllegalArgumentException("ID сотрудника не может быть null");
        }
        staffDao.delete(staffId);
    }

    public Optional<Staff> getStaffById(Long staffId) throws SQLException {
        return staffDao.findById(staffId);
    }

    public Optional<Staff> getStaffByLogin(String login) throws SQLException {
        return staffDao.findByLogin(login);
    }

    public List<Staff> getAllStaff() throws SQLException {
        return staffDao.findAll();
    }

    private void validateStaff(Staff staff) {
        if (staff.getLastName() == null || staff.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Фамилия не может быть пустой");
        }
        if (staff.getFirstName() == null || staff.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
    }
}