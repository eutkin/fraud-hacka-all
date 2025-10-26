package com.github.eutkin.sakuga;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@Disabled
class RequestTest {

    @Test
    void testValidRequestCreation() {
        Request request = new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        );
        
        assertNotNull(request);
        assertEquals("T100000", request.transaction_id());
        assertEquals("ACC123456", request.sender_account());
        assertEquals("ACC654321", request.receiver_account());
        assertEquals(100.0, request.amount());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankTransactionId(String transactionId) {
        assertThrows(Exception.class, () -> new Request(
                transactionId,
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"T12345", "T1234567", "TX123456", "123456"})
    void testRequestWithInvalidTransactionIdPattern(String transactionId) {
        assertThrows(Exception.class, () -> new Request(
                transactionId,
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @Test
    void testRequestWithNullTimestamp() {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                null,
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankSenderAccount(String senderAccount) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                senderAccount,
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ACC12345", "ACC1234567", "AC123456", "123456"})
    void testRequestWithInvalidSenderAccountPattern(String senderAccount) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                senderAccount,
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankReceiverAccount(String receiverAccount) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                receiverAccount,
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ACC12345", "ACC1234567", "AC123456", "123456"})
    void testRequestWithInvalidReceiverAccountPattern(String receiverAccount) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                receiverAccount,
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @Test
    void testRequestWithNullAmount() {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                null,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, -100.0})
    void testRequestWithInvalidAmount(double amount) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                amount,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankTransactionType(String transactionType) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                transactionType,
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "transfer1", "withdraw"})
    void testRequestWithInvalidTransactionType(String transactionType) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                transactionType,
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankMerchantCategory(String merchantCategory) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                merchantCategory,
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "utility", "onlineshop"})
    void testRequestWithInvalidMerchantCategory(String merchantCategory) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                merchantCategory,
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankLocation(String location) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                location,
                "mobile",
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankDeviceUsed(String deviceUsed) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                deviceUsed,
                "card",
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankPaymentChannel(String paymentChannel) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                paymentChannel,
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "credit_card", "ach_transfer"})
    void testRequestWithInvalidPaymentChannel(String paymentChannel) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                paymentChannel,
                "192.168.1.1",
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankIpAddress(String ipAddress) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                ipAddress,
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "192.168.1", "256.1.1.1", "192.168.1.1.1"})
    void testRequestWithInvalidIpAddress(String ipAddress) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                ipAddress,
                "A1B2C3D4"
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "null"})
    void testRequestWithBlankDeviceHash(String deviceHash) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                deviceHash
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"A1B2C3D", "A1B2C3D4E", "a1b2c3d4", "A1B2C3D!"})
    void testRequestWithInvalidDeviceHash(String deviceHash) {
        assertThrows(Exception.class, () -> new Request(
                "T100000",
                LocalDateTime.now(),
                "ACC123456",
                "ACC654321",
                100.0,
                "transfer",
                "utilities",
                "New York",
                "mobile",
                "card",
                "192.168.1.1",
                deviceHash
        ));
    }
}