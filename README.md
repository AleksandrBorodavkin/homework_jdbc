# Student Management System - JDBC CRUD Application

Полнофункциональное консольное Java-приложение для управления данными о студентах в базе данных MySQL с использованием JDBC.

## 🚀 Быстрый старт

### Вариант 1: С Docker (рекомендуется)

```bash
# 1. Запустить MySQL в Docker
docker compose up -d

# 2. Подождать инициализации (60 секунд)
sleep 60

# 3. Запустить приложение
mvn clean compile
mvn exec:java -Dexec.mainClass="org.example.Main"
```

**Или используйте Makefile:**
```bash
make init    # Полная инициализация (Docker + компиляция)
make run     # Запуск приложения
```

### Вариант 2: Локальный MySQL

```bash
# 1. Создать базу данных
mysql -u root -p < database_setup.sql

# 2. Настроить подключение в Main.java (строки 116-118)

# 3. Запустить приложение
mvn clean compile
mvn exec:java -Dexec.mainClass="org.example.Main"
```

---

## 📋 Требования

- **Java** 25
- **Maven** 3.6+
- **MySQL** 8.0+ (или Docker)
- **Docker** 20.10+ и **Docker Compose** (для Docker варианта)

---

## ✨ Функциональность

### CRUD операции

- ✅ **CREATE** - Добавление студента с валидацией
- ✅ **READ** - Просмотр всех с пагинацией (10 записей на страницу), поиск по ID, имени/фамилии, email, фильтрация по возрасту
- ✅ **UPDATE** - Обновление данных с частичным изменением полей
- ✅ **DELETE** - Удаление студента или всех записей

### Технические возможности

- ✅ PreparedStatement (защита от SQL-инъекций)
- ✅ Try-with-resources (автоматическое закрытие ресурсов)
- ✅ Валидация данных (email, возраст, имя, телефон)
- ✅ Проверка уникальности ID и Email
- ✅ Логирование операций
- ✅ Поддержка кириллицы (UTF-8)
- ✅ Форматированный вывод в виде таблиц
- ✅ Пагинация для больших списков (10 записей на страницу)
- ✅ AUTO_INCREMENT для ID (не нужно вводить вручную)

---

## 🗄️ База данных

### Структура таблицы Students

```sql
CREATE TABLE Students (
    Id INT PRIMARY KEY AUTO_INCREMENT,
    Name NVARCHAR(50) NOT NULL,
    Surname NVARCHAR(50) NOT NULL,
    Age INT NOT NULL,
    Phone NVARCHAR(20),
    Email NVARCHAR(100) UNIQUE NOT NULL
);
```

### Параметры подключения (Docker)

- **Host:** localhost
- **Port:** 3306
- **Database:** students_db
- **User:** root
- **Password:** root

### Тестовые данные

При первом запуске автоматически создаются **50 студентов** для демонстрации пагинации.  
**ID генерируется автоматически** - не нужно указывать вручную.

### phpMyAdmin (опционально)

После запуска `docker compose up -d` доступен на http://localhost:8080

---

## 🎮 Меню приложения

```
=======================================================
        STUDENT MANAGEMENT SYSTEM
=======================================================
1. Показать всех студентов
2. Найти студента по ID
3. Добавить нового студента
4. Обновить данные студента
5. Удалить студента
6. Поиск по имени/фамилии
7. Поиск по email
8. Фильтр по возрасту
9. Удалить всех студентов
0. Выход
=======================================================
```

---

## 🐳 Docker команды

### Основные

```bash
# Запустить
docker compose up -d

# Остановить
docker compose down

# Посмотреть логи
docker compose logs -f mysql

# Пересоздать с нуля
docker compose down -v
docker compose up -d
```

### Через Makefile

```bash
make help       # Показать все команды
make up         # Запустить MySQL
make down       # Остановить
make logs       # Логи
make status     # Статус контейнеров
make shell      # MySQL shell
make backup     # Backup БД
make clean      # Удалить всё
make test       # Проверить подключение
```

### Как работает автоимпорт SQL

Docker автоматически выполняет `database_setup.sql` при первом запуске:

```yaml
volumes:
  - ./database_setup.sql:/docker-entrypoint-initdb.d/01-init.sql
```

Файлы в `/docker-entrypoint-initdb.d/` выполняются автоматически один раз при создании контейнера.

---

## ✅ Валидация данных

| Поле | Правила |
|------|---------|
| **ID** | Генерируется автоматически (AUTO_INCREMENT) |
| **Name/Surname** | Буквы, пробелы, дефисы (до 50 символов) |
| **Age** | 16-100 лет |
| **Email** | Формат email, уникальный (до 100 символов) |
| **Phone** | +1234567890 или 1234567890 (опционально) |

---

## 🔤 Поддержка кириллицы

Проект полностью поддерживает русский язык. Если видите иероглифы:

### Быстрое исправление

```bash
# Пересоздать контейнер с правильной кодировкой
docker compose down -v
docker compose up -d
sleep 60
mvn clean compile
mvn exec:java -Dexec.mainClass="org.example.Main"
```

### Для Windows (командная строка)

```cmd
chcp 65001
mvn exec:java -Dexec.mainClass="org.example.Main"
```

### Для Linux/Mac

```bash
export LANG=ru_RU.UTF-8
export LC_ALL=ru_RU.UTF-8
mvn exec:java -Dexec.mainClass="org.example.Main"
```

---

## 🐛 Решение проблем

### Порт 3306 занят

```bash
# Остановить локальный MySQL
sudo systemctl stop mysql

# Или изменить порт в docker-compose.yml
ports:
  - "3307:3306"
# И в Main.java (строка 116)
```

### Контейнер не запускается

```bash
# Посмотреть логи
docker compose logs mysql

# Пересоздать
docker compose down -v
docker compose up -d
```

### База данных не инициализируется

```bash
# Полный сброс
docker compose down -v
docker volume rm homework_jdbc_mysql_data
docker compose up -d
sleep 60
```

### Java не подключается к MySQL

```bash
# Проверить что MySQL готов
docker compose logs mysql | grep "ready for connections"

# Проверить подключение
docker exec students_mysql mysql -uroot -proot -e "SELECT 1"
```

---

## 💾 Backup и Restore

### Создать backup

```bash
# Вручную
docker exec students_mysql mysqldump -uroot -proot students_db > backup.sql

# Через Makefile
make backup
```

### Восстановить backup

```bash
# Вручную
cat backup.sql | docker exec -i students_mysql mysql -uroot -proot students_db

# Через Makefile
make restore FILE=backups/backup.sql
```

---

## 📁 Структура проекта

```
homework_jdbc/
├── pom.xml                          # Maven конфигурация
├── docker-compose.yml               # Docker Compose для MySQL
├── Makefile                         # Команды управления
├── database_setup.sql               # SQL скрипт инициализации
├── README.md                        # Документация
└── src/main/java/org/example/
    └── Main.java                    # Весь код (954 строки)
```

---

## 🎓 Примеры использования

### Добавление студента

```
Выберите опцию: 3

--- ДОБАВЛЕНИЕ НОВОГО СТУДЕНТА ---
(ID будет назначен автоматически)
Введите имя: Иван
Введите фамилию: Петров
Введите возраст: 20
Введите телефон: +79001234567
Введите email: ivan@example.com

✓ Студент успешно добавлен! Присвоен ID: 51
```

### Просмотр всех студентов (с пагинацией)

```
Выберите опцию: 1

--- СПИСОК ВСЕХ СТУДЕНТОВ ---
Всего студентов в базе: 50
+-------+-----------------+-----------------+-----+-----------------+--------------------------------+
| ID    | Name            | Surname         | Age | Phone           | Email                          |
+-------+-----------------+-----------------+-----+-----------------+--------------------------------+
| 1     | Иван            | Иванов          | 20  | +79001234567    | ivan.ivanov@example.com        |
| 2     | Мария           | Петрова         | 22  | +79007654321    | maria.petrova@example.com      |
...
| 10    | Татьяна         | Соколова        | 22  | +79004444444    | tatyana.sokolova@example.com   |
+-------+-----------------+-----------------+-----+-----------------+--------------------------------+

--- Страница 1 из 5 ---
[N] - Следующая страница | [P] - Предыдущая страница | [Q] - Выход
Выберите действие: N

(Показывается следующая страница с записями 11-20)
(Всего 5 страниц по 10 записей)
```

### Поиск по имени

```
Выберите опцию: 6

Введите имя или фамилию: Иван

✓ Найдено студентов: 2
+-------+-----------------+-----------------+-----+-----------------+--------------------------------+
| ID    | Name            | Surname         | Age | Phone           | Email                          |
+-------+-----------------+-----------------+-----+-----------------+--------------------------------+
| 1     | Иван            | Иванов          | 20  | +79001234567    | ivan.ivanov@example.com        |
| 100   | Иван            | Петров          | 20  | +79001234567    | ivan@example.com               |
+-------+-----------------+-----------------+-----+-----------------+--------------------------------+
```

### Обновление данных

```
Выберите опцию: 4

Введите ID студента: 100

Текущие данные:
+-------+-----------------+-----------------+-----+-----------------+--------------------------------+
| ID    | Name            | Surname         | Age | Phone           | Email                          |
+-------+-----------------+-----------------+-----+-----------------+--------------------------------+
| 100   | Иван            | Петров          | 20  | +79001234567    | ivan@example.com               |
+-------+-----------------+-----------------+-----+-----------------+--------------------------------+

Введите новые данные (оставьте пустым, чтобы не изменять):
Новое имя [Иван]: [Enter]
Новая фамилия [Петров]: [Enter]
Новый возраст [20]: 21
Новый телефон [+79001234567]: [Enter]
Новый email [ivan@example.com]: [Enter]

✓ Данные студента успешно обновлены!
```

---

## 🔧 Настройка

### Изменить параметры подключения

Отредактируйте `src/main/java/org/example/Main.java` (строки 116-118):

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/students_db?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8&connectionCollation=utf8mb4_unicode_ci&useUnicode=true";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "root";
```

### Изменить пароли MySQL (docker-compose.yml)

```yaml
environment:
  MYSQL_ROOT_PASSWORD: your_password
  MYSQL_PASSWORD: user_password
```

После изменения:
```bash
docker compose down -v
docker compose up -d
```

---

## 📊 Технологии

- **Java 25** - язык программирования
- **JDBC** - Java Database Connectivity
- **MySQL 8.0** - СУБД
- **Maven** - система сборки
- **Docker** - контейнеризация
- **mysql-connector-j 8.0.33** - MySQL JDBC драйвер

---

## ✅ Что реализовано

- [x] Все CRUD операции
- [x] PreparedStatement (защита от SQL-инъекций)
- [x] Try-with-resources (нет утечек ресурсов)
- [x] Валидация входных данных
- [x] Обработка исключений SQLException
- [x] Логирование операций
- [x] Проверка уникальности ID и Email
- [x] Проверка существования перед UPDATE/DELETE
- [x] Консольное меню
- [x] Поддержка кириллицы (UTF-8)
- [x] Docker поддержка
- [x] phpMyAdmin интерфейс
- [x] Пагинация для списка студентов (10 записей на страницу)
- [x] AUTO_INCREMENT для ID (генерируется автоматически)

---

## 📝 SQL для ручного создания БД

Если не используете Docker:

```sql
-- Создать базу данных
CREATE DATABASE students_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE students_db;

-- Создать таблицу
CREATE TABLE Students (
    Id INT PRIMARY KEY AUTO_INCREMENT,
    Name NVARCHAR(50) NOT NULL,
    Surname NVARCHAR(50) NOT NULL,
    Age INT NOT NULL,
    Phone NVARCHAR(20),
    Email NVARCHAR(100) UNIQUE NOT NULL
);

-- Добавить тестовые данные (автоматически создаётся 50 записей)
-- Id генерируется автоматически, указывать не нужно
INSERT INTO Students (Name, Surname, Age, Phone, Email) VALUES
('Иван', 'Иванов', 20, '+79001234567', 'ivan@example.com');
-- См. database_setup.sql для полного списка
```

---

## 🎯 Полезные команды

```bash
# Проверка окружения
make check

# Полная инициализация
make init

# Запуск приложения
make run

# Работа с MySQL
make shell          # Открыть MySQL shell
make backup         # Создать backup
make test           # Проверить подключение

# Docker управление
make up             # Запустить
make down           # Остановить
make restart        # Перезапустить
make logs           # Смотреть логи
make status         # Статус
make clean          # Удалить всё

# Maven команды
mvn clean compile   # Компиляция
mvn clean install   # Установка зависимостей
```

---

## 📞 FAQ

**Q: Нужно ли устанавливать MySQL на компьютер?**  
A: Нет, если используете Docker. MySQL работает в контейнере.

**Q: Данные сохраняются после остановки?**  
A: Да, если используете `docker compose down` (без `-v`)

**Q: Как удалить всё и начать заново?**  
A: `docker compose down -v` удалит контейнеры и данные

**Q: Как узнать что MySQL готов?**  
A: `docker compose logs mysql | grep "ready for connections"`

**Q: Email не проходит валидацию?**  
A: Email должен быть в формате `user@domain.com`. Проверьте что нет опечаток.

**Q: Кириллица отображается неправильно?**  
A: См. раздел "Поддержка кириллицы" выше.

---

## 📄 Лицензия

Учебный проект для демонстрации работы с JDBC.

---

**Версия:** 1.0  
**Дата:** 2025-10-18  
**Статус:** ✅ Готов к использованию