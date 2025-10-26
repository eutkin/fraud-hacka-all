# Sakuga Transaction Adapter

## Описание

Sakuga Transaction Adapter - это микросервис, предназначенный для приема и обработки транзакционных данных.
Сервис реализован на Java с использованием фреймворка Micronaut и предоставляет REST API для приема данных
о финансовых транзакциях, их валидации, трансформации и последующей отправки в Kafka для дальнейшей обработки.

## Основные функции

- Прием HTTP POST запросов с данными транзакций
- Валидация входящих данных с помощью Jakarta Validation
- Трансформация данных в формат, пригодный для отправки в Kafka
- Отправка трансформированных данных в Kafka топик

## Архитектура

Сервис состоит из следующих основных компонентов:

1. **Application** - точка входа в приложение
2. **EventEndpoint** - REST контроллер для обработки событий
3. **Request** - класс для представления входящего запроса с валидацией
4. **Transformer/DefaultTransformer** - интерфейс и реализация для трансформации данных
5. **Sender/EventSender** - интерфейс и реализация для отправки событий
6. **EventProducer** - Kafka клиент для отправки сообщений

## API

### POST /v1/event

Принимает данные транзакции в формате JSON.

Пример запроса:
```json
{
  "transaction_id": "T100000",
  "timestamp": "2023-10-24T12:00:00",
  "sender_account": "ACC123456",
  "receiver_account": "ACC654321",
  "amount": 100.0,
  "transaction_type": "transfer",
  "merchant_category": "utilities",
  "location": "New York",
  "device_used": "mobile",
  "payment_channel": "card",
  "ip_address": "192.168.1.1",
  "device_hash": "A1B2C3D4"
}
```

## Конфигурация

Основные параметры конфигурации задаются в файле `application.properties`:

- `outcome.producer.topic` - название Kafka топика для отправки сообщений

## Сборка и запуск

Для сборки и запуска приложения используется Maven:

```bash
./mvnw clean package
java -jar target/adapter-0.1.jar
```

## Тестирование

Проект включает unit и integration тесты. Для запуска тестов выполните:

```bash
./mvnw test
```