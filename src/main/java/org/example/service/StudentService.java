package org.example.service;

import org.example.exception.ValidationException;
import org.example.model.Student;
import org.example.repository.StudentRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

public class StudentService {

    private final StudentRepository studentRepository;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z0-9]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9]{10,15}$");
    private static final int MIN_AGE = 16;
    private static final int MAX_AGE = 100;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public int addStudent(Student student) throws ValidationException, SQLException {
        validateStudentData(student);
        if (studentRepository.isEmailExists(student.email(), -1)) {
            throw new ValidationException("Студент с email " + student.email() + " уже существует!");
        }
        return studentRepository.addStudent(student);
    }

    public int getTotalStudentCount() throws SQLException {
        return studentRepository.getTotalStudentCount();
    }

    public List<Student> getStudentsPaginated(int page, int pageSize) throws SQLException {
        return studentRepository.getStudentsPaginated(page, pageSize);
    }

    public Student findStudentById(int id) throws SQLException, ValidationException {
        validateId(id);
        return studentRepository.findStudentById(id);
    }

    public List<Student> findByNameOrSurname(String searchTerm) throws SQLException {
        return studentRepository.findByNameOrSurname(searchTerm);
    }

    public Student findByEmail(String email) throws SQLException, ValidationException {
        validateEmail(email);
        return studentRepository.findByEmail(email);
    }

    public List<Student> filterByAge(int filterType, int... ages) throws SQLException, ValidationException {
        String sql;
        switch (filterType) {
            case 1:
                sql = "SELECT * FROM Students WHERE Age = ?";
                break;
            case 2:
                sql = "SELECT * FROM Students WHERE Age >= ?";
                break;
            case 3:
                sql = "SELECT * FROM Students WHERE Age <= ?";
                break;
            case 4:
                sql = "SELECT * FROM Students WHERE Age BETWEEN ? AND ?";
                break;
            default:
                throw new ValidationException("Неверный тип фильтра!");
        }
        return studentRepository.filterByAge(sql, ages);
    }

    public boolean updateStudent(Student student) throws ValidationException, SQLException {
        validateStudentData(student);
        if (studentRepository.isEmailExists(student.email(), student.id())) {
            throw new ValidationException("Студент с email " + student.email() + " уже существует!");
        }
        return studentRepository.updateStudent(student);
    }

    public boolean deleteStudent(int id) throws SQLException, ValidationException {
        validateId(id);
        return studentRepository.deleteStudent(id);
    }

    public int deleteAllStudents() throws SQLException {
        return studentRepository.deleteAllStudents();
    }

    private void validateStudentData(Student student) throws ValidationException {
        validateName(student.name());
        validateName(student.surname());
        validateAge(student.age());
        validateEmail(student.email());
        if (student.phone() != null && !student.phone().isEmpty()) {
            validatePhone(student.phone());
        }
    }

    private void validateId(int id) throws ValidationException {
        if (id <= 0) {
            throw new ValidationException("ID должен быть положительным числом");
        }
    }

    private void validateName(String name) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Имя/фамилия не может быть пустым");
        }
        if (name.length() > 50) {
            throw new ValidationException("Имя/фамилия не может быть длиннее 50 символов");
        }
        if (!name.matches("^[a-zA-Zа-яА-ЯёЁ\\s-]+$")) {
            throw new ValidationException("Имя/фамилия может содержать только буквы, пробелы и дефисы");
        }
    }

    private void validateAge(int age) throws ValidationException {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new ValidationException("Возраст должен быть в диапазоне от " + MIN_AGE + " до " + MAX_AGE);
        }
    }

    private void validateEmail(String email) throws ValidationException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email не может быть пустым");
        }
        if (email.length() > 100) {
            throw new ValidationException("Email не может быть длиннее 100 символов");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Некорректный формат email");
        }
    }

    private void validatePhone(String phone) throws ValidationException {
        if (phone != null && !phone.trim().isEmpty()) {
            if (phone.length() > 20) {
                throw new ValidationException("Номер телефона не может быть длиннее 20 символов");
            }
            String cleanPhone = phone.replaceAll("[\\s-]", "");
            if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
                throw new ValidationException("Некорректный формат телефона. Используйте формат: +1234567890 или 1234567890");
            }
        }
    }
}
