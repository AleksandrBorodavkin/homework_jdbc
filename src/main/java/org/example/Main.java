package org.example;

import org.example.repository.StudentRepository;
import org.example.service.StudentService;
import org.example.util.DatabaseManager;
import org.example.view.ConsoleView;

import java.util.logging.Logger;

public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        logger.info("Запуск системы управления студентами");

        // Проверка подключения к БД
        if (!DatabaseManager.testConnection()) {
            System.out.println("✗ Не удалось подключиться к базе данных!");
            System.out.println("Убедитесь что:");
            System.out.println("1. MySQL сервер запущен");
            System.out.println("2. База данных 'students_db' создана");
            System.out.println("3. Таблица Students создана");
            return;
        }

        System.out.println("✓ Подключение к базе данных установлено успешно!\n");

        // Инициализация компонентов
        StudentRepository studentRepository = new StudentRepository();
        StudentService studentService = new StudentService(studentRepository);
        ConsoleView consoleView = new ConsoleView(studentService);

        // Запуск основного цикла приложения
        consoleView.run();
    }
}
