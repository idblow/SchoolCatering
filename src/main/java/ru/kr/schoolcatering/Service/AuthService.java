package ru.kr.schoolcatering.Service;

import ru.kr.schoolcatering.DAO.StaffDao;
import ru.kr.schoolcatering.DAO.impl.StaffDaoImpl;
import ru.kr.schoolcatering.model.Staff;
import ru.kr.schoolcatering.tools.DBConnection;
import ru.kr.schoolcatering.tools.PasswordHasher;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final StaffDao staffDao;
    private Staff currentUser;

    public AuthService() {
        this.staffDao = new StaffDaoImpl();
    }

    public boolean login(String login, String password) {
        try {
            DBConnection.login(login, password);
            String hashedPassword = PasswordHasher.hash(password);
            Optional<Staff> staffOpt = staffDao.findByLoginAndPassword(login, hashedPassword);

            if (staffOpt.isPresent()) {
                currentUser = staffOpt.get();
                return true;
            } else {
                DBConnection.closeConnection();
                return false;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public void logout() throws SQLException {
        DBConnection.closeConnection();
        currentUser = null;
    }

}