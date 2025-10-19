-- ==================== СОЗДАНИЕ БАЗЫ ДАННЫХ ====================

-- Создание базы данных students_db
CREATE DATABASE IF NOT EXISTS students_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- Использование созданной базы данных
USE students_db;

-- ==================== СОЗДАНИЕ ТАБЛИЦЫ STUDENTS ====================

-- Удаление таблицы если она существует (для повторного запуска скрипта)
DROP TABLE IF EXISTS Students;

-- Создание таблицы Students
CREATE TABLE Students (
    Id INT PRIMARY KEY AUTO_INCREMENT,
    Name NVARCHAR(50) NOT NULL,
    Surname NVARCHAR(50) NOT NULL,
    Age INT NOT NULL,
    Phone NVARCHAR(20),
    Email NVARCHAR(100) UNIQUE NOT NULL,

    -- Ограничения на значения
    CONSTRAINT chk_age CHECK (Age >= 16 AND Age <= 100),
    CONSTRAINT chk_email CHECK (Email LIKE '%@%.%')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== ИНДЕКСЫ ДЛЯ ОПТИМИЗАЦИИ ====================

-- Индекс для поиска по имени и фамилии
CREATE INDEX idx_name_surname ON Students(Name, Surname);

-- Индекс для поиска по email (уже есть через UNIQUE, но добавляем явно для читаемости)
CREATE INDEX idx_email ON Students(Email);

-- Индекс для фильтрации по возрасту
CREATE INDEX idx_age ON Students(Age);

-- ==================== ТЕСТОВЫЕ ДАННЫЕ ====================

-- Вставка тестовых данных (50 записей для демонстрации пагинации)
-- Id генерируется автоматически
INSERT INTO Students (Name, Surname, Age, Phone, Email) VALUES
('Иван', 'Иванов', 20, '+79001234567', 'ivan.ivanov@example.com'),
('Мария', 'Петрова', 22, '+79007654321', 'maria.petrova@example.com'),
('Алексей', 'Сидоров', 19, '+79009876543', 'alexey.sidorov@example.com'),
('Елена', 'Смирнова', 21, NULL, 'elena.smirnova@example.com'),
('Дмитрий', 'Козлов', 23, '+79005555555', 'dmitry.kozlov@example.com'),
('Анна', 'Волкова', 18, '+79001111111', 'anna.volkova@example.com'),
('Сергей', 'Морозов', 24, '+79002222222', 'sergey.morozov@example.com'),
('Ольга', 'Новикова', 20, '+79003333333', 'olga.novikova@example.com'),
('Михаил', 'Федоров', 25, NULL, 'mikhail.fedorov@example.com'),
('Татьяна', 'Соколова', 22, '+79004444444', 'tatyana.sokolova@example.com'),
('Андрей', 'Лебедев', 21, '+79005678901', 'andrey.lebedev@example.com'),
('Екатерина', 'Павлова', 19, '+79006789012', 'ekaterina.pavlova@example.com'),
('Максим', 'Белов', 23, '+79007890123', 'maxim.belov@example.com'),
('Наталья', 'Егорова', 20, NULL, 'natalya.egorova@example.com'),
('Владимир', 'Соловьев', 24, '+79008901234', 'vladimir.soloviev@example.com'),
('Юлия', 'Кузнецова', 22, '+79009012345', 'yulia.kuznetsova@example.com'),
('Артем', 'Николаев', 18, '+79000123456', 'artem.nikolaev@example.com'),
('Виктория', 'Макарова', 21, '+79001234568', 'victoria.makarova@example.com'),
('Павел', 'Орлов', 25, NULL, 'pavel.orlov@example.com'),
('Ирина', 'Васильева', 19, '+79002345678', 'irina.vasileva@example.com'),
('Роман', 'Зайцев', 23, '+79003456789', 'roman.zaitsev@example.com'),
('Светлана', 'Семенова', 20, '+79004567890', 'svetlana.semenova@example.com'),
('Денис', 'Голубев', 22, NULL, 'denis.golubev@example.com'),
('Александра', 'Виноградова', 24, '+79005678902', 'alexandra.vinogradova@example.com'),
('Илья', 'Романов', 21, '+79006789013', 'ilya.romanov@example.com'),
('Валерия', 'Алексеева', 19, '+79007890124', 'valeria.alekseeva@example.com'),
('Кирилл', 'Степанов', 23, '+79008901235', 'kirill.stepanov@example.com'),
('Дарья', 'Захарова', 20, NULL, 'darya.zakharova@example.com'),
('Николай', 'Борисов', 25, '+79009012346', 'nikolay.borisov@example.com'),
('Полина', 'Королева', 18, '+79000123457', 'polina.koroleva@example.com'),
('Антон', 'Герасимов', 22, '+79001234569', 'anton.gerasimov@example.com'),
('Вероника', 'Григорьева', 21, '+79002345679', 'veronika.grigorieva@example.com'),
('Георгий', 'Мельников', 24, NULL, 'georgiy.melnikov@example.com'),
('Алина', 'Медведева', 19, '+79003456790', 'alina.medvedeva@example.com'),
('Станислав', 'Тихонов', 23, '+79004567891', 'stanislav.tikhonov@example.com'),
('Кристина', 'Филиппова', 20, '+79005678903', 'kristina.filippova@example.com'),
('Егор', 'Комаров', 22, '+79006789014', 'egor.komarov@example.com'),
('Маргарита', 'Давыдова', 18, NULL, 'margarita.davydova@example.com'),
('Тимофей', 'Богданов', 25, '+79007890125', 'timofey.bogdanov@example.com'),
('София', 'Иванова', 21, '+79008901236', 'sofia.ivanova@example.com'),
('Ярослав', 'Калинин', 19, '+79009012347', 'yaroslav.kalinin@example.com'),
('Анастасия', 'Сергеева', 23, '+79000123458', 'anastasia.sergeeva@example.com'),
('Глеб', 'Фролов', 20, NULL, 'gleb.frolov@example.com'),
('Карина', 'Михайлова', 22, '+79001234570', 'karina.mikhailova@example.com'),
('Матвей', 'Антонов', 24, '+79002345680', 'matvey.antonov@example.com'),
('Ксения', 'Тарасова', 18, '+79003456791', 'ksenia.tarasova@example.com'),
('Даниил', 'Кудряшов', 21, '+79004567892', 'daniil.kudryashov@example.com'),
('Евгения', 'Крылова', 19, NULL, 'evgeniya.krylova@example.com'),
('Константин', 'Баранов', 25, '+79005678904', 'konstantin.baranov@example.com'),
('Алиса', 'Федорова', 23, '+79006789015', 'alisa.fedorova@example.com');

-- ==================== ПРОВЕРКА СОЗДАННЫХ ДАННЫХ ====================

-- Вывод всех студентов
SELECT * FROM Students ORDER BY Id;

-- Статистика по таблице
SELECT
    COUNT(*) as 'Всего студентов',
    AVG(Age) as 'Средний возраст',
    MIN(Age) as 'Минимальный возраст',
    MAX(Age) as 'Максимальный возраст',
    COUNT(Phone) as 'Студентов с телефоном'
FROM Students;

-- Информация о структуре таблицы
DESCRIBE Students;

-- ==================== ДОПОЛНИТЕЛЬНЫЕ ПОЛЕЗНЫЕ ЗАПРОСЫ ====================

-- Создание представления для часто используемых запросов
CREATE OR REPLACE VIEW StudentsSummary AS
SELECT
    Id,
    CONCAT(Name, ' ', Surname) as FullName,
    Age,
    COALESCE(Phone, 'не указан') as Phone,
    Email
FROM Students;

-- Проверка представления
SELECT * FROM StudentsSummary;

-- ==================== ЗАВЕРШЕНИЕ ====================

-- Вывод успешного сообщения
SELECT 'База данных students_db успешно создана и инициализирована!' as Status;
SELECT CONCAT('Создано студентов: ', COUNT(*)) as Result FROM Students;
