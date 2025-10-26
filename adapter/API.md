# API Документация Sakuga Transaction Adapter

## Общая информация

Sakuga Transaction Adapter предоставляет REST API для приема данных о финансовых транзакциях. 
API следует принципам REST и использует стандартные HTTP методы.

## Базовый URL

```
http://localhost:8080/v1
```

## Аутентификация

API не требует аутентификации для упрощения интеграции.

## Форматы данных

API принимает и возвращает данные в формате JSON.

## Коды ответов

- `200` - Успешный запрос
- `400` - Некорректный запрос (ошибка валидации)
- `500` - Внутренняя ошибка сервера

## Эндпоинты

### POST /event

Принимает данные транзакции для обработки.

#### Запрос

##### Headers
```
Content-Type: application/json
```

##### Body
```json
{
  "transaction_id": "string",
  "timestamp": "string (ISO 8601)",
  "sender_account": "string",
  "receiver_account": "string",
  "amount": "number",
  "transaction_type": "string",
  "merchant_category": "string",
  "location": "string",
  "device_used": "string",
  "payment_channel": "string",
  "ip_address": "string",
  "device_hash": "string"
}
```

##### Поля запроса

| Поле | Тип | Обязательный | Описание | Формат/Пример |
|------|-----|--------------|----------|---------------|
| transaction_id | string | Да | Идентификатор транзакции | T100000 |
| timestamp | string | Да | Временная метка | 2023-10-24T12:00:00 |
| sender_account | string | Да | Счет отправителя | ACC123456 |
| receiver_account | string | Да | Счет получателя | ACC654321 |
| amount | number | Да | Сумма транзакции | 100.0 |
| transaction_type | string | Да | Тип транзакции | withdrawal, deposit, transfer, payment |
| merchant_category | string | Да | Категория мерчанта | utilities, online, other, entertainment, travel, grocery |
| location | string | Да | Местоположение | New York |
| device_used | string | Да | Тип устройства | mobile, web, atm, pos |
| payment_channel | string | Да | Канал оплаты | card, ACH, wire_transfer, UPI |
| ip_address | string | Да | IP адрес | 192.168.1.1 |
| device_hash | string | Да | Хэш устройства | A1B2C3D4 |

#### Ответ

##### Успешный ответ
```
HTTP/1.1 200 OK
```

##### Ошибка валидации
```
HTTP/1.1 400 Bad Request
```

#### Примеры

##### Запрос
```http
POST /v1/event HTTP/1.1
Content-Type: application/json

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

##### Ответ
```
HTTP/1.1 200 OK