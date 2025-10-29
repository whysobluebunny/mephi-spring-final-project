# Hotel Booking Microservices System

Микросервисная система для бронирования отелей на Spring Boot с использованием Spring Cloud.

## Архитектура системы

Система состоит из следующих микросервисов:

- **API Gateway (порт 8080)** - единая точка входа, маршрутизация запросов, проверка JWT
- **Eureka Server (порт 8761)** - сервис обнаружения и регистрации микросервисов
- **Booking Service** - управление бронированиями, пользователями, аутентификация
- **Hotel Service** - управление отелями и номерами, проверка доступности

## Технологический стек

- **Java 17+**
- **Spring Boot 3.5.7**
- **Spring Cloud 2024.0.2**
- **Spring Security + JWT**
- **Spring Data JPA + H2 Database**
- **Eureka Service Discovery**
- **Spring Cloud Gateway**
- **MapStruct, Lombok**
- **Maven**

## Функциональные возможности

### Для пользователей
- Регистрация и аутентификация по JWT
- Просмотр доступных отелей и номеров
- Создание бронирований с автоподбором номеров
- Просмотр истории бронирований
- Отмена бронирований

### Для администраторов
- CRUD операции с отелями и номерами
- Управление пользователями
- Просмотр статистики загруженности номеров

### Бизнес-логика
- Распределенная транзакция с двухфазным подтверждением
- Компенсирующие действия при ошибках
- Идемпотентность операций
- Равномерное распределение загрузки номеров
- Повторы запросов с экспоненциальной задержкой

## Быстрый старт

### 1. Запуск системы

```bash
# Запуск Eureka Server
mvn -pl eureka-server spring-boot:run

# Запуск API Gateway  
mvn -pl api-gateway spring-boot:run

# Запуск Hotel Service
mvn -pl hotel-service spring-boot:run

# Запуск Booking Service
mvn -pl booking-service spring-boot:run
```

### 2. Регистрация и аутентификация

```bash
# Регистрация пользователя
curl -X POST http://localhost:8080/api/user/register \
  -H "Content-Type: application/json" \
  -d '{"username": "user1", "password": "password123"}'

# Аутентификация и получение токена
TOKEN=$(curl -s -X POST http://localhost:8080/api/user/auth \
  -H "Content-Type: application/json" \
  -d '{"username": "user1", "password": "password123"}' | jq -r '.token')

echo "Token: $TOKEN"
```

### 3. Работа с отелями и номерами

```bash
# Получение списка отелей
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/hotels

# Получение рекомендованных номеров
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/rooms/recommend
```

### 4. Создание бронирования

```bash
# Бронирование с выбором номера
curl -X POST http://localhost:8080/api/booking \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 1,
    "startDate": "2024-12-20",
    "endDate": "2024-12-22",
    "autoSelect": false
  }'

# Автоподбор номера
curl -X POST http://localhost:8080/api/booking \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "startDate": "2024-12-20",
    "endDate": "2024-12-22",
    "autoSelect": true
  }'
```

### 5. Просмотр бронирований

```bash
# История бронирований пользователя
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/bookings

# Получение конкретного бронирования
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/booking/1
```

## API Endpoints

### Booking Service
- `POST /api/user/register` - регистрация пользователя
- `POST /api/user/auth` - аутентификация
- `POST /api/booking` - создание бронирования
- `GET /api/bookings` - история бронирований
- `GET /api/booking/{id}` - получение бронирования
- `DELETE /api/booking/{id}` - отмена бронирования

### Hotel Service
- `GET /api/hotels` - список отелей
- `POST /api/hotels` - создание отеля (ADMIN)
- `GET /api/rooms` - доступные номера
- `GET /api/rooms/recommend` - рекомендованные номера
- `POST /api/rooms` - создание номера (ADMIN)

## Архитектурные особенности

### Распределенная транзакция
1. **PENDING**: Бронирование создается в статусе ожидания
2. **CONFIRMED**: Подтверждение доступности номера от Hotel Service
3. **CANCELLED**: Компенсация при ошибках или таймаутах

### Идемпотентность
- Все операции используют корреляционные идентификаторы
- Повторные запросы не создают дубликаты
- Гарантируется согласованность данных

### Отказоустойчивость
- Повторы запросов с экспоненциальной задержкой
- Таймауты на межсервисные вызовы
- Circuit breaker для обработки сбоев

### Безопасность
- JWT аутентификация с сроком действия 1 час
- Разделение ролей USER/ADMIN
- Самостоятельная проверка JWT каждым сервисом

## Базы данных

### Booking Service (H2)
- **users**: пользователи системы
- **bookings**: бронирования со статусами

### Hotel Service (H2)
- **hotels**: информация об отелях
- **rooms**: номера отелей с статистикой бронирований

## Мониторинг и отладка

### Eureka Dashboard
```
http://localhost:8761
```

### H2 Console
```
# Booking Service
http://localhost:8082/h2-console

# Hotel Service  
http://localhost:8081/h2-console
```

### Логирование
- Сквозная корреляция по bookingId
- Подробное логирование переходов состояний
- Отслеживание компенсирующих действий

## Тестирование

```bash
# Запуск всех тестов
mvn test

# Запуск тестов конкретного сервиса
mvn -pl booking-service test
mvn -pl hotel-service test
```

## Дальнейшее развитие

- Интеграция с внешними платежными системами
- Нотификации по email/SMS
- Расширенная аналитика и отчетность
- Кэширование для повышения производительности
- Контейнеризация с Docker