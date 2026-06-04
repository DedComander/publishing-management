package ru.kafpin10.lab_6kursovic.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;
    private static final String DEFAULT_USER = "admin_app";
    private static final String DEFAULT_PASSWORD = "admin123";
    private static final String URL = "jdbc:postgresql://localhost:5432/publishing_db?currentSchema=publishing";

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Инициализация подключения к БД (вызывается один раз при старте).
     */
    public static void init() {
        try {
            getInstance().internalConnect();
            System.out.println("Подключение к БД успешно установлено.");
        } catch (SQLException e) {
            System.err.println("Не удалось подключиться к БД: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Критическая ошибка: нет соединения с базой данных", e);
        }
    }

    private void internalConnect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
        connection = DriverManager.getConnection(URL, DEFAULT_USER, DEFAULT_PASSWORD);
        connection.createStatement().execute("SET client_encoding = 'UTF8'");
    }

    /**
     * Возвращает активное соединение. Если соединение закрыто или отсутствует,
     * автоматически переподключается с учётными данными по умолчанию.
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            internalConnect();
        }
        return connection;
    }

    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            connection = null;
        }
    }
}