package com.github.eutkin.sakuga.transform;

import com.github.eutkin.sakuga.Request;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DefaultTransformerTest {

    private final DefaultTransformer transformer = new DefaultTransformer();

    @Test
    void testTransformValidRequest() {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertNotNull(result.get("id"));
        assertEquals("T100000", result.get("transaction_id"));
        assertEquals(LocalDateTime.of(2023, 10, 24, 12, 0, 0), result.get("timestamp"));
        assertEquals("ACC123456", result.get("sender_account"));
        assertEquals("ACC654321", result.get("receiver_account"));
        assertEquals(100.0, result.get("amount"));
        assertEquals("transfer", result.get("transaction_type"));
        assertEquals("utilities", result.get("merchant_category"));
        assertEquals("New York", result.get("location"));
        assertEquals("mobile", result.get("device_used"));
        assertEquals("card", result.get("payment_channel"));
        assertEquals("192.168.1.1", result.get("ip_address"));
        assertEquals("A1B2C3D4", result.get("device_hash"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"T100001", "T100002", "T100003"})
    void testTransformWithDifferentTransactionIds(String transactionId) {
        Request request = new Request(
                transactionId,
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(transactionId, result.get("transaction_id"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ACC111111", "ACC222222", "ACC333333"})
    void testTransformWithDifferentSenderAccounts(String senderAccount) {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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
        );

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(senderAccount, result.get("sender_account"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ACC999999", "ACC888888", "ACC777777"})
    void testTransformWithDifferentReceiverAccounts(String receiverAccount) {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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
        );

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(receiverAccount, result.get("receiver_account"));
    }

    @ParameterizedTest
    @ValueSource(doubles = {50.0, 200.0, 1000.0})
    void testTransformWithDifferentAmounts(double amount) {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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
        );

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(amount, result.get("amount"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"withdrawal", "deposit", "payment"})
    void testTransformWithDifferentTransactionTypes(String transactionType) {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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
        );

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(transactionType, result.get("transaction_type"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"online", "other", "entertainment", "travel", "grocery"})
    void testTransformWithDifferentMerchantCategories(String merchantCategory) {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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
        );

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(merchantCategory, result.get("merchant_category"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"London", "Tokyo", "Sydney"})
    void testTransformWithDifferentLocations(String location) {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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
        );

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(location, result.get("location"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"web", "atm", "pos"})
    void testTransformWithDifferentDeviceUsed(String deviceUsed) {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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
        );

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(deviceUsed, result.get("device_used"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ACH", "wire_transfer", "UPI"})
    void testTransformWithDifferentPaymentChannels(String paymentChannel) {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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
        );

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(paymentChannel, result.get("payment_channel"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"10.0.0.1", "172.16.0.1", "192.168.0.1"})
    void testTransformWithDifferentIpAddresses(String ipAddress) {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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
        );

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(ipAddress, result.get("ip_address"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"E5F6G7H8", "I9J0K1L2", "M3N4O5P6"})
    void testTransformWithDifferentDeviceHashes(String deviceHash) {
        Request request = new Request(
                "T100000",
                LocalDateTime.of(2023, 10, 24, 12, 0, 0),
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
        );

        Map<String, Object> result = transformer.transform(request);

        assertNotNull(result);
        assertEquals(deviceHash, result.get("device_hash"));
    }
}