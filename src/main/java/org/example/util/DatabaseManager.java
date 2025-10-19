package org.example.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/students_db?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8&connectionCollation=utf8mb4_unicode_ci&useUnicode=true";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    private static final Logger logger = Logger.getLogger(DatabaseManager.class.getName());

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            logger.info("MySQL JDBC Driver зарегистрирован успешно");
        } catch (ClassNotFoundException e) {
            logger.severe("MySQL JDBC Driver не найден: " + e.getMessage());
            // Это критическая ошибка, приложение не сможет работать.
            // Бросаем RuntimeException, чтобы остановить запуск.
            throw new RuntimeException("MySQL JDBC Driver не найден!", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            logger.warning("Не удалось установить соединение с БД: " + e.getMessage());
            return false;
        }
    }
}
