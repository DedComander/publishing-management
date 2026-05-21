package ru.kafpin10.lab_6kursovic.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/publishing_db?currentSchema=publishing";
    private static final String USER = "postgres";
    private static final String PASSWORD = "12345";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        // Устанавливаем кодировку UTF-8 для корректного отображения русских символов
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("SET client_encoding = 'UTF8'");
        }
        return conn;
    }
}