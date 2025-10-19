# Makefile для управления Docker контейнерами Student Management System

SHELL := /bin/bash

.PHONY: help up down restart logs status clean rebuild backup restore test run

# Цвета для вывода
GREEN=\033[0;32m
YELLOW=\033[1;33m
RED=\033[0;31m
NC=\033[0m # No Color

# Переменные
COMPOSE_FILE=docker-compose.yml
CONTAINER_NAME=students_mysql
DB_NAME=students_db

help: ## Показать справку
	@printf "$(GREEN)Student Management System - Docker Commands$(NC)\n"
	@printf "\n"
	@printf "$(YELLOW)Доступные команды:$(NC)\n"
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  $(GREEN)%-15s$(NC) %s\n", $$1, $$2}'
	@printf "\n"

up: ## Запустить MySQL контейнер
	@printf "$(GREEN)Запуск MySQL в Docker...$(NC)\n"
	docker compose up -d
	@printf "$(GREEN)✓ MySQL запущен!$(NC)\n"
	@printf "$(YELLOW)Ожидайте 30-60 секунд для полной инициализации...$(NC)\n"

down: ## Остановить контейнеры
	@printf "$(YELLOW)Остановка контейнеров...$(NC)\n"
	docker compose down
	@printf "$(GREEN)✓ Контейнеры остановлены!$(NC)\n"

restart: ## Перезапустить контейнеры
	@printf "$(YELLOW)Перезапуск контейнеров...$(NC)\n"
	docker compose restart
	@printf "$(GREEN)✓ Контейнеры перезапущены!$(NC)\n"

logs: ## Посмотреть логи MySQL
	@printf "$(GREEN)Логи MySQL (Ctrl+C для выхода):$(NC)\n"
	docker compose logs -f mysql

status: ## Показать статус контейнеров
	@printf "$(GREEN)Статус контейнеров:$(NC)\n"
	docker compose ps

clean: ## Удалить контейнеры и данные
	@printf "$(RED)⚠ ВНИМАНИЕ! Это удалит все данные!$(NC)\n"
	@printf "Продолжить? [y/N] "; \
	read REPLY; \
	if [ "$$REPLY" = "y" ] || [ "$$REPLY" = "Y" ]; then \
		docker compose down -v; \
		printf "$(GREEN)✓ Контейнеры и данные удалены!$(NC)\n"; \
	else \
		printf "$(YELLOW)Отменено.$(NC)\n"; \
	fi

rebuild: clean up ## Пересоздать контейнеры с нуля
	@printf "$(GREEN)✓ Контейнеры пересозданы!$(NC)\n"

backup: ## Создать backup базы данных
	@printf "$(GREEN)Создание backup...$(NC)\n"
	@mkdir -p backups
	docker exec $(CONTAINER_NAME) mysqldump -uroot -proot $(DB_NAME) > backups/backup_$$(date +%Y%m%d_%H%M%S).sql
	@printf "$(GREEN)✓ Backup создан в директории backups/$(NC)\n"

restore: ## Восстановить из backup (использование: make restore FILE=backups/backup.sql)
	@if [ -z "$(FILE)" ]; then \
		printf "$(RED)✗ Укажите файл: make restore FILE=backups/backup.sql$(NC)\n"; \
		exit 1; \
	fi
	@printf "$(YELLOW)Восстановление из $(FILE)...$(NC)\n"
	cat $(FILE) | docker exec -i $(CONTAINER_NAME) mysql -uroot -proot $(DB_NAME)
	@printf "$(GREEN)✓ База данных восстановлена!$(NC)\n"

test: ## Проверить подключение к MySQL
	@printf "$(GREEN)Проверка подключения к MySQL...$(NC)\n"
	@docker exec $(CONTAINER_NAME) mysql -uroot -proot -e "SELECT 'Connection OK' as Status, VERSION() as Version;" 2>/dev/null && \
		printf "$(GREEN)✓ MySQL работает корректно!$(NC)\n" || \
		printf "$(RED)✗ Не удалось подключиться к MySQL$(NC)\n"

shell: ## Открыть MySQL shell
	@printf "$(GREEN)Подключение к MySQL (exit для выхода)...$(NC)\n"
	docker exec -it $(CONTAINER_NAME) mysql -uroot -proot $(DB_NAME)

bash: ## Открыть bash в контейнере MySQL
	@printf "$(GREEN)Bash в контейнере MySQL (exit для выхода)...$(NC)\n"
	docker exec -it $(CONTAINER_NAME) bash

run: ## Запустить Java приложение
	@printf "$(GREEN)Компиляция и запуск приложения...$(NC)\n"
	mvn clean compile
	mvn exec:java -Dexec.mainClass="org.example.Main"

compile: ## Только компиляция
	@printf "$(GREEN)Компиляция проекта...$(NC)\n"
	mvn clean compile

install: ## Установить зависимости
	@printf "$(GREEN)Установка зависимостей...$(NC)\n"
	mvn clean install

init: up ## Полная инициализация (запуск Docker + компиляция)
	@printf "$(YELLOW)Ожидание запуска MySQL (60 секунд)...$(NC)\n"
	@sleep 60
	@printf "$(GREEN)Компиляция проекта...$(NC)\n"
	@mvn clean install
	@printf "\n"
	@printf "$(GREEN)╔════════════════════════════════════════╗$(NC)\n"
	@printf "$(GREEN)║  ✓ Инициализация завершена!            ║$(NC)\n"
	@printf "$(GREEN)║                                        ║$(NC)\n"
	@printf "$(GREEN)║  MySQL:      http://localhost:3306     ║$(NC)\n"
	@printf "$(GREEN)║  phpMyAdmin: http://localhost:8080     ║$(NC)\n"
	@printf "$(GREEN)║                                        ║$(NC)\n"
	@printf "$(GREEN)║  Запуск приложения: make run           ║$(NC)\n"
	@printf "$(GREEN)╚════════════════════════════════════════╝$(NC)\n"

stats: ## Показать статистику использования ресурсов
	@printf "$(GREEN)Статистика контейнеров:$(NC)\n"
	docker stats --no-stream $(CONTAINER_NAME)

inspect: ## Показать детальную информацию о контейнере
	@printf "$(GREEN)Информация о контейнере MySQL:$(NC)\n"
	docker inspect $(CONTAINER_NAME) | grep -A 20 "NetworkSettings"

phpmyadmin: ## Открыть phpMyAdmin в браузере
	@printf "$(GREEN)Открытие phpMyAdmin...$(NC)\n"
	@which xdg-open > /dev/null && xdg-open http://localhost:8080 || \
	which open > /dev/null && open http://localhost:8080 || \
	printf "$(YELLOW)Откройте вручную: http://localhost:8080$(NC)\n"

check: ## Проверить все зависимости
	@printf "$(GREEN)Проверка окружения:$(NC)\n"
	@which docker > /dev/null && printf "$(GREEN)✓ Docker установлен$(NC)\n" || printf "$(RED)✗ Docker не найден$(NC)\n"
	@docker compose version > /dev/null 2>&1 && printf "$(GREEN)✓ Docker Compose установлен$(NC)\n" || printf "$(RED)✗ Docker Compose не найден$(NC)\n"
	@which mvn > /dev/null && printf "$(GREEN)✓ Maven установлен$(NC)\n" || printf "$(RED)✗ Maven не найден$(NC)\n"
	@which java > /dev/null && printf "$(GREEN)✓ Java установлен$(NC)\n" || printf "$(RED)✗ Java не найден$(NC)\n"
	@printf "\n"
	@java -version 2>&1 | head -1
	@mvn -version 2>&1 | head -1

# Алиасы для удобства
start: up ## Алиас для up
stop: down ## Алиас для down
log: logs ## Алиас для logs

# По умолчанию показываем справку
.DEFAULT_GOAL := help
