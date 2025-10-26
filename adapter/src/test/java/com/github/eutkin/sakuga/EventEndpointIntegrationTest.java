package com.github.eutkin.sakuga;

import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.OffsetReset;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.context.annotation.Property;
import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.core.util.SupplierUtil;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.client.BlockingHttpClient;
import io.micronaut.http.client.HttpClient;
import io.micronaut.runtime.server.EmbeddedServer;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import io.micronaut.test.support.TestPropertyProvider;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

@MicronautTest(contextBuilder = EagerSingletonContextBuilder.class)
@Testcontainers(disabledWithoutDocker = true)
@Property(name = "outcome.producer.topic", value = "transactions")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class EventEndpointIntegrationTest implements TestPropertyProvider {

    @Container
    static final KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("apache/kafka-native:latest"));

    @Inject
    EmbeddedServer server;

    Supplier<BlockingHttpClient> bClient = SupplierUtil.memoizedNonEmpty(() ->
            server.getApplicationContext().createBean(HttpClient.class, server.getURL())
                    .toBlocking());


    @Inject
    TestTransactionListener testTransactionListener;

    @ParameterizedTest
    @CsvFileSource(resources = "/transactions_example.csv", numLinesToSkip = 1)
    void testEventEndpointWithValidData(
            String id,
            String transaction_id,
            String timestamp,
            String sender_account,
            String receiver_account,
            String amount,
            String transaction_type,
            String merchant_category,
            String location,
            String device_used,
            String is_fraud,
            String fraud_type,
            String time_since_last_transaction,
            String spending_deviation_score,
            String velocity_score,
            String geo_anomaly_score,
            String payment_channel,
            String ip_address,
            String device_hash) {

        // Arrange
        String jsonRequest = String.format(
                "{" +
                        "\"transaction_id\": \"%s\"," +
                        "\"timestamp\": \"%s\"," +
                        "\"sender_account\": \"%s\"," +
                        "\"receiver_account\": \"%s\"," +
                        "\"amount\": %s," +
                        "\"transaction_type\": \"%s\"," +
                        "\"merchant_category\": \"%s\"," +
                        "\"location\": \"%s\"," +
                        "\"device_used\": \"%s\"," +
                        "\"payment_channel\": \"%s\"," +
                        "\"ip_address\": \"%s\"," +
                        "\"device_hash\": \"%s\"" +
                        "}",
                transaction_id,
                timestamp,
                sender_account,
                receiver_account,
                amount,
                transaction_type,
                merchant_category,
                location,
                device_used,
                payment_channel,
                ip_address,
                device_hash
        );

        // Reset latch and clear received messages
        testTransactionListener.reset();

        // Act
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        bClient.get().exchange(request);

        // Assert
        try {
            boolean messageReceived = testTransactionListener.latch.await(10, TimeUnit.SECONDS);
            assertTrue(messageReceived, "Сообщение должно быть получено в Kafka");

            Map<String, Object> receivedTransaction = testTransactionListener.getReceivedTransactions().values().iterator().next();
            assertEquals(transaction_id, receivedTransaction.get("transaction_id"));
            assertEquals(sender_account, receivedTransaction.get("sender_account"));
            assertEquals(receiver_account, receivedTransaction.get("receiver_account"));
            assertEquals(Double.parseDouble(amount), receivedTransaction.get("amount"));
            assertEquals(transaction_type, receivedTransaction.get("transaction_type"));
            assertEquals(merchant_category, receivedTransaction.get("merchant_category"));
            assertEquals(location, receivedTransaction.get("location"));
            assertEquals(device_used, receivedTransaction.get("device_used"));
            assertEquals(payment_channel, receivedTransaction.get("payment_channel"));
            assertEquals(ip_address, receivedTransaction.get("ip_address"));
            assertEquals(device_hash, receivedTransaction.get("device_hash"));
        } catch (InterruptedException e) {
            fail("Тест прерван: " + e.getMessage());
        }
    }

    @Test
    void testEventEndpointWithInvalidData() {
        // Arrange
        String invalidJsonRequest = "{" +
                "\"transaction_id\": \"INVALID\"," +  // Неверный формат
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"INVALID\"," +  // Неверный формат
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": -100.0," +  // Отрицательная сумма
                "\"transaction_type\": \"invalid_type\"," +  // Неверный тип
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", invalidJsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @Override
    public @NonNull Map<String, String> getProperties() {
        if (!kafka.isRunning()) {
            kafka.start();
        }
        return Map.of("kafka.bootstrap.servers", kafka.getBootstrapServers());
    }

    @KafkaListener(
            offsetReset = OffsetReset.EARLIEST,
            groupId = "test-group"
    )
    @Requires(property = "outcome.producer.topic")
    static class TestTransactionListener {
        private CountDownLatch latch = new CountDownLatch(1);
        private final Map<String, Map<String, Object>> receivedTransactions = new ConcurrentHashMap<>();

        @Topic("${outcome.producer.topic}")
        void receive(Map<String, Object> transaction) {
            receivedTransactions.put((String) transaction.get("id"), transaction);
            latch.countDown();
        }

        public CountDownLatch getLatch() {
            return latch;
        }

        public Map<String, Map<String, Object>> getReceivedTransactions() {
            return receivedTransactions;
        }

        public void reset() {
            receivedTransactions.clear();
            latch = new CountDownLatch(1);
        }
    }
}