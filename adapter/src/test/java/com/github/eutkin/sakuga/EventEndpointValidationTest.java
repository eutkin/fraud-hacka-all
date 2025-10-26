package com.github.eutkin.sakuga;

import io.micronaut.context.annotation.Property;
import io.micronaut.core.util.SupplierUtil;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.client.BlockingHttpClient;
import io.micronaut.http.client.HttpClient;
import io.micronaut.runtime.server.EmbeddedServer;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@MicronautTest(contextBuilder = EagerSingletonContextBuilder.class)
@Property(name = "kafka.enabled", value = "false")
class EventEndpointValidationTest {

    @Inject
    EmbeddedServer server;

    Supplier<BlockingHttpClient> bClient = SupplierUtil.memoizedNonEmpty(() ->
            server.getApplicationContext().createBean(HttpClient.class, server.getURL())
                    .toBlocking());

    @Test
    void testValidRequest() {
        // Arrange
        String jsonRequest = """
                {\
                "transaction_id": "T100000",\
                "timestamp": "2023-10-24T12:00:00",\
                "sender_account": "ACC123456",\
                "receiver_account": "ACC654321",\
                "amount": 100.0,\
                "transaction_type": "transfer",\
                "merchant_category": "utilities",\
                "location": "New York",\
                "device_used": "mobile",\
                "payment_channel": "card",\
                "ip_address": "192.168.1.1",\
                "device_hash": "A1B2C3D4"\
                }""";

        // Act
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        var response = bClient.get().exchange(request);

        // Assert
        assertEquals(200, response.getStatus().getCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankTransactionId(String transactionId) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"" + transactionId + "\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"T12345", "T1234567", "TX123456", "123456"})
    void testRequestWithInvalidTransactionIdPattern(String transactionId) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"" + transactionId + "\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @Test
    void testRequestWithNullTimestamp() {
        // Arrange
        String jsonRequest = """
                {\
                "transaction_id": "T100000",\
                "timestamp": null,\
                "sender_account": "ACC123456",\
                "receiver_account": "ACC654321",\
                "amount": 100.0,\
                "transaction_type": "transfer",\
                "merchant_category": "utilities",\
                "location": "New York",\
                "device_used": "mobile",\
                "payment_channel": "card",\
                "ip_address": "192.168.1.1",\
                "device_hash": "A1B2C3D4"\
                }""";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankSenderAccount(String senderAccount) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"" + senderAccount + "\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ACC12345", "ACC1234567", "AC123456", "123456"})
    void testRequestWithInvalidSenderAccountPattern(String senderAccount) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"" + senderAccount + "\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankReceiverAccount(String receiverAccount) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"" + receiverAccount + "\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ACC12345", "ACC1234567", "AC123456", "123456"})
    void testRequestWithInvalidReceiverAccountPattern(String receiverAccount) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"" + receiverAccount + "\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @Test
    void testRequestWithNullAmount() {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": null," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, -100.0})
    void testRequestWithInvalidAmount(double amount) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": " + amount + "," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankTransactionType(String transactionType) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"" + transactionType + "\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "transfer1", "withdraw"})
    void testRequestWithInvalidTransactionType(String transactionType) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"" + transactionType + "\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankMerchantCategory(String merchantCategory) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"" + merchantCategory + "\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "utility", "onlineshop"})
    void testRequestWithInvalidMerchantCategory(String merchantCategory) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"" + merchantCategory + "\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void testRequestWithBlankLocation(String location) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"" + location + "\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void testRequestWithBlankDeviceUsed(String deviceUsed) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"" + deviceUsed + "\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankPaymentChannel(String paymentChannel) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"" + paymentChannel + "\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "credit_card", "ach_transfer"})
    void testRequestWithInvalidPaymentChannel(String paymentChannel) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"" + paymentChannel + "\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankIpAddress(String ipAddress) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"" + ipAddress + "\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "192.168.1", "256.1.1.1", "192.168.1.1.1"})
    void testRequestWithInvalidIpAddress(String ipAddress) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"" + ipAddress + "\"," +
                "\"device_hash\": \"A1B2C3D4\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankDeviceHash(String deviceHash) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"" + deviceHash + "\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"A1B2C3D", "A1B2C3D4E", "a1b2c3d4", "A1B2C3D!"})
    void testRequestWithInvalidDeviceHash(String deviceHash) {
        // Arrange
        String jsonRequest = "{" +
                "\"transaction_id\": \"T100000\"," +
                "\"timestamp\": \"2023-10-24T12:00:00\"," +
                "\"sender_account\": \"ACC123456\"," +
                "\"receiver_account\": \"ACC654321\"," +
                "\"amount\": 100.0," +
                "\"transaction_type\": \"transfer\"," +
                "\"merchant_category\": \"utilities\"," +
                "\"location\": \"New York\"," +
                "\"device_used\": \"mobile\"," +
                "\"payment_channel\": \"card\"," +
                "\"ip_address\": \"192.168.1.1\"," +
                "\"device_hash\": \"" + deviceHash + "\"" +
                "}";

        // Act & Assert
        HttpRequest<String> request = HttpRequest.POST("/v1/event", jsonRequest);
        assertThrows(Exception.class, () -> bClient.get().exchange(request));
    }
}