# Taxi Demo — Spring Boot JMS Demo

## Опис проєкту

Спрощена трансакційна розподілена система "Диспетчерська служба таксі" на базі Spring Boot + ActiveMQ + PostgreSQL.

**Мета:** Мінімальний робочий приклад, який можна запустити локально і продемонструвати повний цикл обробки замовлення:
- Створення замовлення → Публікація JMS-повідомлення → Обробка водієм → Callback на диспетчер → Оновлення статусу

## Архітектура

Проєкт складається з трьох модулів:

### 1. **common** (Спільний модуль)
Містить спільні класи для обміну повідомленнями між сервісами:
- `OrderMessage` — повідомлення про нове замовлення
- `OrderStatus` — enum статусів замовлення (NEW, ASSIGNED, CONFIRMED, REJECTED, CANCELLED)
- `OrderStatusUpdate` — повідомлення про оновлення статусу

### 2. **dispatcher-service** (Диспетчерська служба)
Spring Boot застосунок, який:
- Надає REST API для створення замовлень
- Зберігає замовлення в PostgreSQL
- Відправляє замовлення водіям через JMS (черга `taxi.orders`)
- Отримує callback від водіїв через JMS (черга `taxi.order-status`)
- Оновлює статуси замовлень в БД

**Порт:** 8080

### 3. **driver-service** (Служба водія)
Spring Boot застосунок, який:
- Отримує замовлення від диспетчера через JMS
- Симулює обробку замовлення (з випадковою затримкою 1-3 секунди)
- Приймає або відхиляє замовлення (80% прийняття, 20% відхилення)
- Відправляє callback зі статусом на диспетчер через JMS

**Порт:** 8081

## Технології

- **Java 17**
- **Spring Boot 3.2.6**
- **Spring JMS** (для роботи з ActiveMQ)
- **PostgreSQL** (для зберігання замовлень)
- **Apache ActiveMQ** (JMS брокер)
- **Maven** (система збірки)

## Вимоги перед запуском

### 1. PostgreSQL

Створіть базу даних та користувача:

```sql
CREATE DATABASE taxi_db;
CREATE USER taxi WITH PASSWORD 'taxi';
GRANT ALL PRIVILEGES ON DATABASE taxi_db TO taxi;
```

**Параметри підключення:**
- Host: `localhost`
- Port: `5432`
- Database: `taxi_db`
- Username: `taxi`
- Password: `taxi`

### 2. Apache ActiveMQ

Завантажте та запустіть ActiveMQ:
- Завантажте з [https://activemq.apache.org/](https://activemq.apache.org/)
- Запустіть брокер (за замовчуванням працює на порту 61616)

Або використайте Docker:

```bash
docker run -d --name activemq -p 61616:61616 -p 8161:8161 apache/activemq-artemis:latest
```

**Параметри підключення:**
- Broker URL: `tcp://localhost:61616`
- Username: `admin`
- Password: `admin`

**Web консоль ActiveMQ:** [http://localhost:8161](http://localhost:8161) (якщо використовується ActiveMQ Classic)

## Збірка проєкту

З кореневої директорії проєкту виконайте:

```bash
mvn clean install
```

Це збере всі модулі та встановить їх у локальний Maven репозиторій.

## Запуск сервісів

### 1. Запуск Dispatcher Service

```bash
cd dispatcher-service
mvn spring-boot:run
```

Або з кореневої директорії:

```bash
mvn spring-boot:run -pl dispatcher-service
```

Сервіс запуститься на порту **8080**.

### 2. Запуск Driver Service

В новому терміналі:

```bash
cd driver-service
mvn spring-boot:run
```

Або з кореневої директорії:

```bash
mvn spring-boot:run -pl driver-service
```

Сервіс запуститься на порту **8081**.

## Використання API

### Створення замовлення

**POST** `/api/orders`

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "clientName": "Іван Петренко",
    "fromLocation": "вул. Хрещатик, 1",
    "toLocation": "вул. Лесі Українки, 10"
  }'
```

**Відповідь:**

```json
{
  "id": 1,
  "clientName": "Іван Петренко",
  "fromLocation": "вул. Хрещатик, 1",
  "toLocation": "вул. Лесі Українки, 10",
  "status": "NEW"
}
```

### Перегляд замовлення

**GET** `/api/orders/{id}`

```bash
curl http://localhost:8080/api/orders/1
```

**Відповідь:**

```json
{
  "id": 1,
  "clientName": "Іван Петренко",
  "fromLocation": "вул. Хрещатик, 1",
  "toLocation": "вул. Лесі Українки, 10",
  "status": "CONFIRMED"
}
```

## Потік обробки замовлення

1. **Клієнт створює замовлення** через REST API
   - Dispatcher зберігає замовлення в PostgreSQL зі статусом `NEW`
   - Dispatcher відправляє JMS повідомлення в чергу `taxi.orders`

2. **Driver отримує замовлення** з JMS черги
   - Симулює обробку (1-3 секунди)
   - З імовірністю 80% приймає (`CONFIRMED`), 20% відхиляє (`REJECTED`)

3. **Driver відправляє callback** в чергу `taxi.order-status`
   - Повідомлення містить `orderId` та новий `status`

4. **Dispatcher отримує callback**
   - Оновлює статус замовлення в PostgreSQL

## Можливі статуси замовлення

- `NEW` — замовлення створено, відправлено водію
- `ASSIGNED` — замовлення призначено водію (не використовується в поточній версії)
- `CONFIRMED` — водій підтвердив замовлення
- `REJECTED` — водій відхилив замовлення
- `CANCELLED` — замовлення скасовано (не використовується в поточній версії)

## Структура проєкту

```
taxidemo/
├── common/                          # Спільний модуль
│   └── src/main/java/common/
│       ├── OrderMessage.java        # Повідомлення про замовлення
│       ├── OrderStatus.java         # Enum статусів
│       └── OrderStatusUpdate.java   # Повідомлення про оновлення статусу
│
├── dispatcher-service/              # Диспетчерська служба
│   └── src/main/java/dispatcher/
│       ├── DispatcherApplication.java
│       ├── config/
│       │   └── JmsConfig.java       # JMS конфігурація
│       ├── controller/
│       │   └── OrderController.java # REST API контролер
│       ├── service/
│       │   └── OrderService.java    # Бізнес-логіка
│       ├── listener/
│       │   └── OrderStatusListener.java # JMS listener для callback
│       ├── Order.java               # JPA entity
│       ├── OrderRepository.java    # JPA repository
│       └── CreateOrderRequest.java  # DTO для створення замовлення
│
├── driver-service/                  # Служба водія
│   └── src/main/java/driver/
│       ├── DriverApplication.java
│       ├── config/
│       │   └── JmsConfig.java       # JMS конфігурація
│       ├── listener/
│       │   └── OrderListener.java   # JMS listener для замовлень
│       └── service/
│           └── OrderProcessingService.java # Логіка обробки замовлень
│
└── pom.xml                          # Root POM
```

## Налаштування

### Dispatcher Service

Файл: `dispatcher-service/src/main/resources/application.yml`

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/taxi_db
    username: taxi
    password: taxi
  jpa:
    hibernate:
      ddl-auto: update
      show-sql: true
  activemq:
    broker-url: tcp://localhost:61616
    user: admin
    password: admin

app:
  jms:
    queue: taxi.orders
    callback-queue: taxi.order-status
```

### Driver Service

Файл: `driver-service/src/main/resources/application.yml`

```yaml
server:
  port: 8081

spring:
  activemq:
    broker-url: tcp://localhost:61616
    user: admin
    password: admin

app:
  jms:
    order-queue: taxi.orders
    callback-queue: taxi.order-status
```

## Моніторинг

### Логи сервісів

Обидва сервіси виводять в консоль:
- Отримання замовлень (Driver)
- Обробку замовлень (Driver)
- Відправку callback (Driver)
- Отримання callback (Dispatcher)
- Оновлення статусів (Dispatcher)

### ActiveMQ Web Console

Якщо використовується ActiveMQ Classic, відкрийте:
- URL: [http://localhost:8161](http://localhost:8161)
- Логін: `admin`
- Пароль: `admin`

Тут можна переглянути:
- Черги повідомлень (`taxi.orders`, `taxi.order-status`)
- Кількість повідомлень
- Статистику обробки

### PostgreSQL

Перевірити створені замовлення:

```sql
SELECT * FROM orders;
```

## Розширення функціоналу

Можливі покращення:

1. **Додати веб-інтерфейс** для перегляду замовлень
2. **Реалізувати транзакційність** для гарантії доставки повідомлень
3. **Додати обробку помилок** та retry механізм
4. **Реалізувати багато водіїв** з конкурентною обробкою
5. **Додати автентифікацію** та авторизацію
6. **Додати метрики** та моніторинг (Prometheus, Grafana)
7. **Реалізувати додаткові статуси** (ASSIGNED, CANCELLED)
8. **Додати тести** (unit, integration)

## Відомі обмеження

- Симуляція обробки замовлення (випадковий вибір прийняття/відхилення)
- Відсутність обробки помилок та retry механізму
- Відсутність транзакційного JMS
- Один водій обробляє замовлення послідовно

## Автор

Проєкт створено як демонстрація використання Spring Boot + JMS + PostgreSQL для розподілених систем.

