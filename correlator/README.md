# Correlator

## Зависимости

- Apache Kafka, топики:
    - топик на чтение событий
    - топик на запись событий
- Admin Backend
- OLTP Collector по gRPC для отправки телеметрии

## Конфигурация

| Параметр                           | Описание                                               | По умолчанию |
|------------------------------------|--------------------------------------------------------|--------------|
| env.MICRONAUT_SERVER_PORT          | HTTP порт для служебных ручек                          | 8085         |
| env.OUTCOME_EVENT_PRODUCER_TOPIC   | Имя исходящего топика с событиями                      |              |
| env.OUTCOME.EVENT.PRODUCE.TIMEOUT  | Таймаут на отправку                                    | 100ms        |
| env.INCOME_EVENT_CONSUMER_TOPIC    | Имя входящего топика с событиями                       |              |
| env.INCOME_EVENT_CONSUMER_GROUP_ID | Имя группы Kafka consumer                              |              |
| env.STATE_ATTRIBUTE_ENDPOINT       | Адрес удаленного сервера для загрузки списка атрибутов |              |
| env.STATE_RULE_ENDPOINT            | Адрес удаленного сервера для загрузки списка правил    |              |
| env.OTEL_EXPORTER_OTLP_ENDPOINT    | Адрес для сборка телеметрии по gRPC (4317 порт)        |              |
| env.KAFKA_BOOTSTRAP_SERVERS        | Адрес для запятую брокера Kafka                        |              |

## CI

```bash
./mvnw package -Dpackaging=docker-native
```

## Служебные ручки

Покажет внутреннее состояние правил.
```http request
GET http://localhost:8085/rule
```

Покажет актуальный список атрибутов
```http request
GET http://localhost:8085/attribute
```

