package com.github.eutkin.sakuga.income;


import io.micronaut.core.annotation.NonNull;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import io.micronaut.test.support.TestPropertyProvider;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.testcontainers.shaded.org.awaitility.Awaitility.await;

@Testcontainers(disabledWithoutDocker = true)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@MicronautTest
public class IncomeEventHandlerIntegrationTest implements TestPropertyProvider {

    // PostgreSQL
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    // Kafka (опционален, но добавлен для полноты)
    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));


    @BeforeAll
    static void initDatabase() throws Exception {
        try (Connection conn = DriverManager.getConnection(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword());
             Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS transaction (
                        id UUID NOT NULL PRIMARY KEY,
                        timestamp TIMESTAMP NOT NULL,
                        additional_properties JSONB
                    )
                    """);
        }
    }

    @Inject
    TransactionKafkaProducer kafkaProducer;

    @Test
    void testReceive_kafkaRecords_insertedIntoPostgres(

    ) throws Exception {
        // Given: имитация Kafka-сообщений
        long now = Instant.now().toEpochMilli();

        final Map<String, Object> event = Map.of(
                "id", UUID.randomUUID().toString(),
                "timestamp", System.currentTimeMillis(),
                "amount", 100.2
        );

        Thread.sleep(1000);

        kafkaProducer.send(event.get("id").toString(), now, event);


        await()
                .pollInterval(Duration.ofSeconds(1))
                .atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> {

                    // Then: проверяем данные в БД
                    try (Connection conn = DriverManager.getConnection(
                            postgres.getJdbcUrl(),
                            postgres.getUsername(),
                            postgres.getPassword());
                         var rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM transaction")) {
                        rs.next();
                        assertThat(rs.getInt(1)).isEqualTo(1);
                    }
                });
    }

    @Override
    public @NonNull Map<String, String> getProperties() {
        if (!kafka.isRunning()) {
            kafka.start();
        }
        if (!postgres.isRunning()) {
            postgres.start();
        }
        return Map.of(
                "kafka.enabled", "true",
                "kafka.bootstrap.servers", kafka.getBootstrapServers(),
                "datasources.default.password", postgres.getPassword(),
                "datasources.default.url", postgres.getJdbcUrl(),
                "datasources.default.username", postgres.getUsername(),
                "income.event.consumer.group_id", "transaction-api.consumer",
                "income.event.consumer.topic", "transaction_topic",
                "outcome.producer.topic", "transaction_topic"
        );
    }


}