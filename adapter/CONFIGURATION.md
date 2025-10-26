# Конфигурация Sakuga Transaction Adapter

## Обзор

Sakuga Transaction Adapter использует конфигурационный файл `application.properties` 
для настройки различных аспектов приложения, включая параметры Micronaut, метрики, 
трассировку и Kafka.

## Файл конфигурации

Основной файл конфигурации: `src/main/resources/application.properties`

## Параметры конфигурации

### Основные параметры приложения

| Параметр | Значение по умолчанию | Описание |
|----------|----------------------|----------|
| `micronaut.application.name` | `adapter` | Название приложения в Micronaut |

### Метрики

| Параметр | Значение по умолчанию | Описание |
|----------|----------------------|----------|
| `micronaut.metrics.enabled` | `true` | Включение/выключение метрик |
| `micronaut.metrics.export.prometheus.descriptions` | `true` | Включение описаний метрик для Prometheus |
| `micronaut.metrics.export.prometheus.enabled` | `true` | Включение экспорта метрик в Prometheus |
| `micronaut.metrics.export.prometheus.step` | `PT1M` | Интервал сбора метрик (1 минута) |

### Трассировка (OpenTelemetry)

| Параметр | Значение по умолчанию | Описание |
|----------|----------------------|----------|
| `otel.traces.exporter` | `otlp,logging` | Экспортеры трассировки (OTLP и логирование) |

### Kafka

| Параметр | Значение по умолчанию | Описание |
|----------|----------------------|----------|
| `outcome.producer.topic` | `transactions` | Название Kafka топика для отправки транзакционных данных |

## Пример файла конфигурации

```properties
# Название приложения в Micronaut
micronaut.application.name=adapter

# Настройки метрик Micronaut
micronaut.metrics.enabled=true
micronaut.metrics.export.prometheus.descriptions=true
micronaut.metrics.export.prometheus.enabled=true
micronaut.metrics.export.prometheus.step=PT1M

# Настройки OpenTelemetry
otel.traces.exporter=otlp,logging

# Название Kafka топика для отправки транзакционных данных
outcome.producer.topic=transactions
```

## Переменные окружения

Приложение также может использовать переменные окружения для переопределения параметров конфигурации:

- `OUTCOME_PRODUCER_TOPIC` - переопределяет название Kafka топика

## Дополнительная конфигурация

Для продакшн среды может потребоваться дополнительная конфигурация Kafka, 
включая параметры подключения к брокерам, настройки безопасности и т.д. 
Эти параметры могут быть добавлены в файл конфигурации в соответствии 
с документацией Micronaut Kafka.