package org.example.view;

import org.example.exception.ValidationException;
import org.example.model.Student;
import org.example.service.StudentService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class ConsoleView {

    private final StudentService studentService;
    private final Scanner scanner = new Scanner(System.in);
    private static final Logger logger = Logger.getLogger(ConsoleView.class.getName());

    public ConsoleView(StudentService studentService) {
        this.studentService = studentService;
    }

    public void run() {
        boolean running = true;
        while (running) {
            displayMenu();
            try {
                System.out.print("Выберите опцию: ");
                int choice = Integer.parseInt(scanner.nextLine().trim());

                switch (choice) {
                    case 1: showAllStudents(); break;
                    case 2: findStudentById(); break;
                    case 3: addNewStudent(); break;
                    case 4: updateStudent(); break;
                    case 5: deleteStudent(); break;
                    case 6: searchByNameOrSurname(); break;
                    case 7: searchByEmail(); break;
                    case 8: filterByAge(); break;
                    case 9: deleteAllStudents(); break;
                    case 0:
                        running = false;
                        System.out.println("\n✓ Выход из программы. До свидания!");
                        logger.info("Программа завершена пользователем");
                        break;
                    default:
                        System.out.println("✗ Неверная опция! Попробуйте снова.");
                }

                if (running && choice != 0) {
                    System.out.println("\nНажмите Enter для продолжения...");
                    scanner.nextLine();
                }

            } catch (NumberFormatException e) {
                System.out.println("✗ Ошибка: введите число!");
            }
        }
        scanner.close();
    }

    private void displayMenu() {
        System.out.println("\n" + "=".repeat(55));
        System.out.println("        STUDENT MANAGEMENT SYSTEM");
        System.out.println("=".repeat(55));
        System.out.println("1. Показать всех студентов");
        System.out.println("2. Найти студента по ID");
        System.out.println("3. Добавить нового студента");
        System.out.println("4. Обновить данные студента");
        System.out.println("5. Удалить студента");
        System.out.println("6. Поиск по имени/фамилии");
        System.out.println("7. Поиск по email");
        System.out.println("8. Фильтр по возрасту");
        System.out.println("9. Удалить всех студентов");
        System.out.println("0. Выход");
        System.out.println("=".repeat(55));
    }

    private void addNewStudent() {
        System.out.println("\n--- ДОБАВЛЕНИЕ НОВОГО СТУДЕНТА ---");
        try {
            System.out.print("Введите имя: ");
            String name = scanner.nextLine().trim();
            System.out.print("Введите фамилию: ");
            String surname = scanner.nextLine().trim();
            System.out.print("Введите возраст: ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Введите телефон (или оставьте пустым): ");
            String phoneInput = scanner.nextLine().trim();
            String phone = phoneInput.isEmpty() ? null : phoneInput;
            System.out.print("Введите email: ");
            String email = scanner.nextLine().trim();

            Student student = new Student(name, surname, age, phone, email);

            int generatedId = studentService.addStudent(student);
            System.out.println("✓ Студент успешно добавлен! Присвоен ID: " + generatedId);
            logger.info(String.format("Добавлен студент: ID=%d, Name=%s, Surname=%s", generatedId, student.name(), student.surname()));

        } catch (NumberFormatException e) {
            System.out.println("✗ Ошибка: неверный формат числа!");
        } catch (ValidationException | SQLException e) {
            System.out.println("✗ Ошибка: " + e.getMessage());
            logger.warning("Ошибка при добавлении студента: " + e.getMessage());
        }
    }

    private void showAllStudents() {
        System.out.println("\n--- СПИСОК ВСЕХ СТУДЕНТОВ ---");
        try {
            int totalStudents = studentService.getTotalStudentCount();
            if (totalStudents == 0) {
                System.out.println("База данных пуста. Студенты не найдены.");
                return;
            }

            System.out.println("Всего студентов в базе: " + totalStudents);
            final int PAGE_SIZE = 10;
            int totalPages = (int) Math.ceil((double) totalStudents / PAGE_SIZE);
            int currentPage = 1;

            while (true) {
                List<Student> students = studentService.getStudentsPaginated(currentPage, PAGE_SIZE);
                if (!students.isEmpty()) {
                    displayStudentsTable(students);
                }

                System.out.println("\n--- Страница " + currentPage + " из " + totalPages + " ---");
                System.out.println("[N] - Следующая страница | [P] - Предыдущая страница | [Q] - Выход");
                System.out.print("Выберите действие: ");
                String action = scanner.nextLine().trim().toUpperCase();

                if (action.equals("Q") || action.isEmpty()) break;
                if (action.equals("N")) {
                    if (currentPage < totalPages) currentPage++;
                    else System.out.println("✗ Это последняя страница!");
                } else if (action.equals("P")) {
                    if (currentPage > 1) currentPage--;
                    else System.out.println("✗ Это первая страница!");
                } else {
                    System.out.println("✗ Неверная команда!");
                }
            }
            logger.info("Просмотрен список студентов. Всего: " + totalStudents);
        } catch (SQLException e) {
            System.out.println("✗ Ошибка при получении списка студентов: " + e.getMessage());
            logger.severe("Ошибка получения списка студентов: " + e.getMessage());
        }
    }

    private void findStudentById() {
        System.out.println("\n--- ПОИСК СТУДЕНТА ПО ID ---");
        try {
            System.out.print("Введите ID студента: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            Student student = studentService.findStudentById(id);
            if (student != null) {
                System.out.println("\n✓ Студент найден:");
                displayStudentsTable(List.of(student));
                logger.info("Найден студент с ID: " + id);
            } else {
                System.out.println("✗ Студент с ID " + id + " не найден.");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Ошибка: неверный формат ID!");
        } catch (ValidationException | SQLException e) {
            System.out.println("✗ Ошибка: " + e.getMessage());
            logger.warning("Ошибка поиска студента по ID: " + e.getMessage());
        }
    }

    private void searchByNameOrSurname() {
        System.out.println("\n--- ПОИСК ПО ИМЕНИ/ФАМИЛИИ ---");
        System.out.print("Введите имя или фамилию для поиска: ");
        String searchTerm = scanner.nextLine().trim();
        if (searchTerm.isEmpty()) {
            System.out.println("✗ Поисковый запрос не может быть пустым!");
            return;
        }
        try {
            List<Student> students = studentService.findByNameOrSurname(searchTerm);
            if (students.isEmpty()) {
                System.out.println("✗ Студенты не найдены по запросу: " + searchTerm);
            } else {
                System.out.println("\n✓ Найдено студентов: " + students.size());
                displayStudentsTable(students);
            }
            logger.info("Поиск по имени/фамилии: " + searchTerm + ". Найдено: " + students.size());
        } catch (SQLException e) {
            System.out.println("✗ Ошибка при поиске: " + e.getMessage());
            logger.severe("Ошибка поиска по имени/фамилии: " + e.getMessage());
        }
    }

    private void searchByEmail() {
        System.out.println("\n--- ПОИСК ПО EMAIL ---");
        System.out.print("Введите email: ");
        String email = scanner.nextLine().trim();
        try {
            Student student = studentService.findByEmail(email);
            if (student != null) {
                System.out.println("\n✓ Студент найден:");
                displayStudentsTable(List.of(student));
                logger.info("Найден студент с email: " + email);
            } else {
                System.out.println("✗ Студент с email " + email + " не найден.");
            }
        } catch (ValidationException | SQLException e) {
            System.out.println("✗ Ошибка: " + e.getMessage());
            logger.warning("Ошибка поиска по email: " + e.getMessage());
        }
    }

    private void filterByAge() {
        System.out.println("\n--- ФИЛЬТР ПО ВОЗРАСТУ ---");
        System.out.println("1. Равен определенному возрасту");
        System.out.println("2. Больше или равен");
        System.out.println("3. Меньше или равен");
        System.out.println("4. В диапазоне");
        try {
            System.out.print("Выберите тип фильтра: ");
            int filterType = Integer.parseInt(scanner.nextLine().trim());
            int[] ages;
            switch (filterType) {
                case 1:
                    System.out.print("Введите возраст: ");
                    ages = new int[]{Integer.parseInt(scanner.nextLine().trim())};
                    break;
                case 2:
                    System.out.print("Введите минимальный возраст: ");
                    ages = new int[]{Integer.parseInt(scanner.nextLine().trim())};
                    break;
                case 3:
                    System.out.print("Введите максимальный возраст: ");
                    ages = new int[]{Integer.parseInt(scanner.nextLine().trim())};
                    break;
                case 4:
                    System.out.print("Введите минимальный возраст: ");
                    int ageFrom = Integer.parseInt(scanner.nextLine().trim());
                    System.out.print("Введите максимальный возраст: ");
                    int ageTo = Integer.parseInt(scanner.nextLine().trim());
                    ages = new int[]{ageFrom, ageTo};
                    break;
                default:
                    System.out.println("✗ Неверный тип фильтра!");
                    return;
            }
            List<Student> students = studentService.filterByAge(filterType, ages);
            if (students.isEmpty()) {
                System.out.println("✗ Студенты не найдены по заданному фильтру.");
            } else {
                System.out.println("\n✓ Найдено студентов: " + students.size());
                displayStudentsTable(students);
            }
            logger.info("Фильтр по возрасту. Найдено: " + students.size());
        } catch (NumberFormatException e) {
            System.out.println("✗ Ошибка: неверный формат числа!");
        } catch (ValidationException | SQLException e) {
            System.out.println("✗ Ошибка: " + e.getMessage());
            logger.warning("Ошибка фильтрации по возрасту: " + e.getMessage());
        }
    }

    private void updateStudent() {
        System.out.println("\n--- ОБНОВЛЕНИЕ ДАННЫХ СТУДЕНТА ---");
        try {
            System.out.print("Введите ID студента для обновления: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            Student currentStudent = studentService.findStudentById(id);
            if (currentStudent == null) {
                System.out.println("✗ Студент с ID " + id + " не найден!");
                return;
            }

            System.out.println("\nТекущие данные студента:");
            displayStudentsTable(List.of(currentStudent));
            System.out.println("\nВведите новые данные (оставьте пустым, чтобы не изменять):");

            System.out.print("Новое имя [" + currentStudent.name() + "]: ");
            String nameStr = scanner.nextLine().trim();
            String name = nameStr.isEmpty() ? currentStudent.name() : nameStr;

            System.out.print("Новая фамилия [" + currentStudent.surname() + "]: ");
            String surnameStr = scanner.nextLine().trim();
            String surname = surnameStr.isEmpty() ? currentStudent.surname() : surnameStr;

            System.out.print("Новый возраст [" + currentStudent.age() + "]: ");
            String ageStr = scanner.nextLine().trim();
            int age = ageStr.isEmpty() ? currentStudent.age() : Integer.parseInt(ageStr);

            System.out.print("Новый телефон [" + (currentStudent.phone() != null ? currentStudent.phone() : "не указан") + "]: ");
            String phoneStr = scanner.nextLine().trim();
            String phone;
            if (phoneStr.isEmpty()) {
                phone = currentStudent.phone();
            } else if (phoneStr.equalsIgnoreCase("null") || phoneStr.equalsIgnoreCase("удалить")) {
                phone = null;
            } else {
                phone = phoneStr;
            }

            System.out.print("Новый email [" + currentStudent.email() + "]: ");
            String emailStr = scanner.nextLine().trim();
            String email = emailStr.isEmpty() ? currentStudent.email() : emailStr;

            Student updatedStudent = new Student(id, name, surname, age, phone, email);

            if (studentService.updateStudent(updatedStudent)) {
                System.out.println("\n✓ Данные студента успешно обновлены!");
                logger.info("Обновлен студент с ID: " + id);
            } else {
                System.out.println("✗ Не удалось обновить данные студента.");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Ошибка: неверный формат числа!");
        } catch (ValidationException | SQLException e) {
            System.out.println("✗ Ошибка: " + e.getMessage());
            logger.warning("Ошибка обновления студента: " + e.getMessage());
        }
    }

    private void deleteStudent() {
        System.out.println("\n--- УДАЛЕНИЕ СТУДЕНТА ---");
        try {
            System.out.print("Введите ID студента для удаления: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            Student student = studentService.findStudentById(id);
            if (student == null) {
                System.out.println("✗ Студент с ID " + id + " не найден!");
                return;
            }

            System.out.println("\nСтудент для удаления:");
            displayStudentsTable(List.of(student));
            System.out.print("\nВы уверены, что хотите удалить этого студента? (да/нет): ");
            String confirmation = scanner.nextLine().trim().toLowerCase();

            if (!confirmation.equals("да") && !confirmation.equals("y")) {
                System.out.println("Удаление отменено.");
                return;
            }

            if (studentService.deleteStudent(id)) {
                System.out.println("✓ Студент успешно удален!");
                logger.info("Удален студент с ID: " + id);
            } else {
                System.out.println("✗ Не удалось удалить студента.");
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Ошибка: неверный формат ID!");
        } catch (ValidationException | SQLException e) {
            System.out.println("✗ Ошибка: " + e.getMessage());
            logger.warning("Ошибка удаления студента: " + e.getMessage());
        }
    }

    private void deleteAllStudents() {
        System.out.println("\n--- УДАЛЕНИЕ ВСЕХ СТУДЕНТОВ ---");
        System.out.println("⚠ ВНИМАНИЕ! Это действие удалит ВСЕ записи из таблицы Students!");
        System.out.print("Введите 'УДАЛИТЬ ВСЕ' для подтверждения: ");
        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equals("УДАЛИТЬ ВСЕ")) {
            System.out.println("Удаление отменено.");
            return;
        }
        try {
            int rowsAffected = studentService.deleteAllStudents();
            System.out.println("✓ Удалено студентов: " + rowsAffected);
            logger.info("Удалены все студенты. Всего удалено: " + rowsAffected);
        } catch (SQLException e) {
            System.out.println("✗ Ошибка при удалении: " + e.getMessage());
            logger.severe("Ошибка удаления всех студентов: " + e.getMessage());
        }
    }

    private void displayStudentsTable(List<Student> students) {
        String separator = "+" + "-".repeat(7) + "+" + "-".repeat(17) + "+" + "-".repeat(17) + "+"
                         + "-".repeat(5) + "+" + "-".repeat(17) + "+" + "-".repeat(32) + "+";
        System.out.println(separator);
        System.out.printf("| %-5s | %-15s | %-15s | %-3s | %-15s | %-30s |%n",
                         "ID", "Name", "Surname", "Age", "Phone", "Email");
        System.out.println(separator);
        for (Student student : students) {
            System.out.printf("| %-5d | %-15s | %-15s | %-3d | %-15s | %-30s |%n",
                student.id(),
                student.name(),
                student.surname(),
                student.age(),
                student.phone() != null ? student.phone() : "N/A",
                student.email());
        }
        System.out.println(separator);
    }
}
