# Sakuga: Production-Ready Транзакционный Антифрод

## О команде

Мы — бывшие разработчики крупнейшей транзакционной омниканальной онлайн антифрод-платформы в Европе.  
Наше решение было адаптировано под общие рыночные требования и выпущено как отдельный продукт.  
Две наши антифрод-платформы (v1 и v2) успешно работают с 2021 года в банках и других крупных организациях.

Команда в первую очередь состоит из аналитиков — специалистов, глубоко погружённых в бизнес- и технические особенности антифрод-платформ.  
Мы имеем уникальный опыт взаимодействия с антифрод-аналитиками банков и хорошо понимаем особенности их работы — от бизнес-процессов заведения атрибутов до технологий расчёта витрин на оффлайн-истории операций.

## О проекте

У нас есть закрытый проект ядра антифрод-платформы **Sakuga**, в котором реализованы лучшие наработки.

> _Моменты, когда анимация выкручивается на максимум, называются сакугой. И кто бы что ни говорил — выглядит это великолепно._  
> Поэтому проект и был назван Сакугой — так как всё было переработано под единственную цель: сделать эффективную обработку транзакций «на лету».

Ядро написано на Golang и RedPanda (читай Apache Kafka) и обеспечивает очень низкую задержку (critical для онлайн-антифрода, особенно в карточных каналах) и низкое потребление ресурсов.

Так как стек хакатона не предполагал Golang, мы реализовали проект с нуля на Java, заимствовав только идеи из Sakuga.

Цель — не production-ready система, а демонстрация концепций, применимых в боевом решении.

### Ключевые нефункциональные требования к антифрод-платформе

Антифрод состоит из трёх частей:
- **Ядро** (обработка транзакций: трансформация, расчёт по истории, обогащения, проверка правилами) — mission-critical.
- **Рабочее место аналитика** (настройка правил, списков, администрирование) — business-critical.
- **Рабочее место оператора** (обработка инцидентов) — business-critical.

Требования к ядру:
- Сверхвысокая надёжность (включая репликацию между дата-центрами)
- Низкие сайзинги (из-за необходимости резервирования ресурсов)
- Устойчивость к дубликатам и транзакциям из будущего/прошлого
- Горизонтальное масштабирование
- Устойчивость к DDoS и всплескам трафика (недопустимо терять транзакции)

### Продемонстрированные концепции

- **Низкое потребление ресурсов** за счёт компиляции микросервисов ядра в нативный код через Micronaut + GraalVM:  
  время рестарта < 300 мс, отсутствие «прогрева» JVM.
- **Надёжная постобработка** через Apache Kafka/RedPanda (запись в хранилища, уведомления).
- **Отдельное хранилище транзакций** — позволяет заменить Postgres на более эффективное решение (например, YDB).
- **Высокая эффективность вставки**:  
  batch-чтение из Kafka (`max.poll.records`, `max.poll.interval.ms`) → вставка через `COPY` во временную таблицу → перенос в основную через `INSERT ... ON CONFLICT DO NOTHING` → **защита от дубликатов**.
- **Собственный язык правил и интерпретатор** — безопасность, производительность, гибкость.
- **OpenTelemetry + автоинструментирование + структурированное логирование**.
- **Загрузка правил и атрибутов Correlator на этапе бутстрапа** — исключает пропуск транзакций без проверки при старте.

## Архитектура

### Обоснование

Архитектура разделена на слабосвязанные компоненты, взаимодействующие через Kafka и HTTP. Это обеспечивает:
- масштабируемость,
- отказоустойчивость,
- возможность независимого развёртывания и обновления.

### Технологические особенности

- Ядро (Adapter, Correlator, Transaction API) собрано в нативные образы через Micronaut + GraalVM.
- Все компоненты ядра экспортируют телеметрию в OpenTelemetry.
- В качестве прокси используется **Caddy**.

### Общая схема архитектуры

```mermaid
flowchart LR
    subgraph External
        A[HTTP Транзакции]
        B[UI Пользователь]
    end

    subgraph Ingress
        C[Caddy Proxy]
    end

    subgraph Core
        D[Adapter]
        T1[transaction]
        E[Correlator]
        T2[handled-transaction]
        F[Transaction API]
    end

    subgraph Backend
        G[Admin Backend]
        H[Telegram Sender]
        I[Email Sender]
    end

    subgraph Data
        J[(Transaction DB)]
        K[(Admin DB)]
    end

    subgraph Observability
        M[Grafana / OTel LGTM]
    end

    A --> D
    D --> T1
    T1 --> E
    E --> T2
    T2 --> F
    F --> J
    T2 --> H
    T2 --> I
    H --> N[Telegram API]
    I --> O[SMTP Service]
    B --> C
    C --> G
    C --> F
    G --> K
    H --> G
    I --> G

    D -.-> M
    E -.-> M
    F -.-> M

    classDef topic fill:#f0f0f0,stroke:#666,color:#333;
    class T1,T2 topic;
```

> **Примечание**:
> - `topic1` = `transaction`
> - `topic2` = `handled-transaction`
> - Сторонние сервисы: Kafka, SMTP, Telegram API, Grafana/OTel LGTM — не являются частью кодовой базы проекта.

---

### Adapter

#### Стек
Java, Micronaut, GraalVM CE, OpenTelemetry, Log4j2, Maven

#### Сборка и запуск
```bash
./mvnw clean deploy -Dpackaging=docker-native -Dmicronaut.aot.enable=true -DskipTests=true
```

---

### Correlator

#### Стек
Java, Micronaut, GraalVM CE, OpenTelemetry, Log4j2, Maven

#### Сборка и запуск
```bash
./mvnw clean deploy -Dpackaging=docker-native -Dmicronaut.aot.enable=true -DskipTests=true
```

---

### Transaction API

#### Стек
Java, Micronaut, GraalVM CE, OpenTelemetry, Log4j2, Maven

#### Сборка и запуск
```bash
./mvnw clean deploy -Dpackaging=docker-native -Dmicronaut.aot.enable=true -DskipTests=true
```

---

### Admin Backend

#### Стек
Java, Spring Boot, Maven

#### Сборка
```bash
./mvnw clean deploy spring-boot:build-image-no-fork
```

---

### UI

#### Стек
TypeScript, Next.js 15, Tailwind CSS, TanStack Query, Node.js

#### Сборка
```bash
npm i --prefer-offline && \
  npm run build && \
    docker build . -t $CI_REGISTRY_IMAGE:latest && \
    docker push $CI_REGISTRY_IMAGE:latest
```

---

### Telegram Sender

#### Стек
Python

---

### Email Sender

#### Стек
Python

---

### Proxy

Используется **Caddy** как reverse proxy для маршрутизации запросов от UI к Admin Backend и Transaction API.

---

## Нереализованные моменты в архитектуре

### Кэширующий прокси для Правил/Атрибутов/Списков рассылки

Для обеспечения надёжности запросы из ядра в Admin Backend должны проходить через кэширующий прокси с уровнем доступности выше, чем у Admin Backend (так как ядро — mission-critical, а Admin Backend — business-critical).

---

### Подсистема отчётов

Предназначена для построения аналитических отчётов по обработанным транзакциям.

**Модули**:
- OLAP-БД (ClickHouse / YDB)
- Transaction Writer (запись в OLAP)
- Reports Backend (управление шаблонами)
- Reports Core (формирование отчётов)
- БД Report Template
- Kafka

**Поток данных**:
1. Proxy → Reports Backend → сохранение шаблона → Kafka (`report-tasks`)
2. Reports Core ← Kafka → OLAP → формирование отчёта → пользователь

```mermaid
flowchart LR
    UI[UI]
    Proxy[Caddy Proxy]
    ReportsBackend[Reports Backend]
    ReportsCore[Reports Core]
    ReportDB[(Report Template DB)]
    TransactionWriter[Transaction Writer]
    OLAP[(OLAP DB)]
    Kafka[Kafka]
    Handled[handled-transaction]

    UI --> Proxy
    Proxy --> ReportsBackend
    ReportsBackend --> ReportDB
    ReportsBackend -->|report-tasks| Kafka
    Kafka --> ReportsCore
    ReportsCore --> OLAP
    ReportsCore --> UI
    Handled --> TransactionWriter
    TransactionWriter --> OLAP
```

---

### Подсистема ML-правил

Обогащает транзакции скорингом через модели градиентного бустинга (XGBoost, CatBoost).

**Принцип работы**:
1. Загрузка модели через UI → ML Backend → БД ML
2. ML Core загружает модель при старте и обогащает транзакции из Kafka
3. ML Writer сохраняет сырые скоры в БД ML
4. Normalizator рассчитывает перцентили (0.5–0.9999) и строит функцию нормализации
5. При обработке транзакции ядро присваивает нормализованный скор (0–1000) → используется в правилах

Важные нюансы:

- Нормализация:
  1. Модель выдает сырое значение риска вида `0.00045432`. Это не пригодно для использования
  2. Это значение должно быть приведено к числу от 0 до 1000
  3. Для этого мы храним в БД все сырые значения с окном в 3 дня
  4. Считаем значения процентилей: 0.5, 0.75, 0.85, 0.90, 0.95, 0.97, 0.99, 0.999, 0.9999
  5. Каждому значению процентиля присвается верхняя граница очков: например для 0.5 
  граница от 0 до 100, для 0.75 – от 109 до 200, etc
  6. Строится кусочно-линейная функция для интерполяции (apache commons math)
  7. Через эту функцию прогоняется сырое значение риска и получаем количество очков в нормализованном виде.
  8. Например, если процентиль 0.5 равен `0.0005432`, то сырое значение риска `0.00045432` 
  превращается в 64 очков риска (условно)

**Преимущества**:
- Снижение false-positive
- Интерпретируемость (feature importance)

```mermaid
flowchart LR
UI[UI]
Proxy[Caddy Proxy]
MLBackend[ML Backend]
MLDB[(ML DB)]
CachingProxy[Caching Proxy]
MLCore[ML Core]
MLWriter[ML Writer]
Normalizator[Normalizator]
Kafka[Kafka]
Transaction[transaction]
Handled[handled-transaction]

    UI --> Proxy
    Proxy --> MLBackend
    MLBackend --> MLDB
    MLDB --> CachingProxy
    CachingProxy --> MLCore
    Transaction --> MLCore
    MLCore -->|enriched| Handled
    Handled --> MLWriter
    MLWriter --> MLDB
    MLDB --> Normalizator
    Normalizator -->|percentiles| CachingProxy
```

---

### Обогащение по истории операций

Подсистема агрегирует историю операций по атрибутам корреляции (номер карты, аккаунты) с временным окном.

Самая тяжелая и сложная подсистема.

Подробно расписывать не буду, но как минимум стоит помнить про влияение очистки старых транзакций на процесс обработки
новых, а так же что количество транзакций по атрибутам корреляции распределены по принципу Парето:
20% значений атрибутов корреляции производят 80% всех транзакций.

Например, 20% мерчантов генерируют 80% всех транзакций. Это нужно иметь ввиду при реализации, а так же особенностей
расчетов через временное окно: граница этого окна рассчитывается от текущего времени транзакции и тут важно, что это
не время сервера, а время транзакции (timestamp атрибут)

**Особенности**:
- Время окна рассчитывается от **timestamp транзакции**, а не от системного времени
- Распределение транзакций по атрибутам подчиняется закону Парето (20% значений → 80% транзакций)
- Требует учёта влияния очистки старых данных на обработку новых
