package ru.kr.schoolcatering.tools;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/school_catering";

    private static Connection connection;
    private static String currentUser;

    public static Connection login(String login, String password) throws SQLException {
        Connection conn = DriverManager.getConnection(URL, login, password);
        connection = conn;
        currentUser = login;
        return conn;
    }

    public static Connection getConnection() {
        return connection;
    }

    public static String getCurrentUser() {
        return currentUser;
    }

    public static void closeConnection() throws SQLException {
        connection.close();
    }

    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

}