package com.github.eutkin.sakuga;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

/**
 * Record для представления входящего запроса с данными транзакции.
 *
 * <p>Этот record содержит все необходимые поля для описания транзакции, включая
 * идентификатор транзакции, временные метки, информацию об отправителе и получателе,
 * сумму, тип транзакции и дополнительные метаданные.</p>
 *
 * <p>Все поля валидируются с помощью аннотаций Jakarta Validation для обеспечения
 * корректности данных перед обработкой.</p>
 *
 * @author eutkin
 * @version 0.1
 * @since 1.0
 */
@Introspected
@Serdeable.Deserializable
public record Request(

        /**
         * Идентификатор транзакции.
         *
         * <p>Должен соответствовать паттерну TXXXXXX, где X - цифра.
         * Например: T100000</p>
         *
         * @see jakarta.validation.constraints.NotBlank
         * @see jakarta.validation.constraints.Pattern
         */
        @NotBlank(message = "Transaction ID is required")
        @Pattern(regexp = "^T\\d{6}$", message = "Transaction ID must match pattern T100000")
        String transaction_id,

        /**
         * Временная метка транзакции.
         *
         * <p>Представляет собой дату и время совершения транзакции в формате ISO 8601.</p>
         *
         * @see jakarta.validation.constraints.NotNull
         */
        @NotNull(message = "Timestamp is required")
        LocalDateTime timestamp,

        /**
         * Номер счета отправителя.
         *
         * <p>Должен соответствовать паттерну ACCXXXXXX, где X - цифра.
         * Например: ACC877572</p>
         *
         * @see jakarta.validation.constraints.NotBlank
         * @see jakarta.validation.constraints.Pattern
         */
        @NotBlank(message = "Sender account is required")
        @Pattern(regexp = "^ACC\\d{6}$", message = "Sender account must match pattern ACC877572")
        String sender_account,

        /**
         * Номер счета получателя.
         *
         * <p>Должен соответствовать паттерну ACCXXXXXX, где X - цифра.
         * Например: ACC388389</p>
         *
         * @see jakarta.validation.constraints.NotBlank
         * @see jakarta.validation.constraints.Pattern
         */
        @NotBlank(message = "Receiver account is required")
        @Pattern(regexp = "^ACC\\d{6}$", message = "Receiver account must match pattern ACC388389")
        String receiver_account,

        /**
         * Сумма транзакции.
         *
         * <p>Должна быть положительным числом, не равным нулю.</p>
         *
         * @see jakarta.validation.constraints.Positive
         * @see jakarta.validation.constraints.NotNull
         */
        @Positive(message = "Amount must be positive")
        @NotNull(message = "Amount must be not null")
        Double amount,

        /**
         * Тип транзакции.
         *
         * <p>Должен быть одним из следующих значений:
         * <ul>
         *   <li>withdrawal - снятие средств</li>
         *   <li>deposit - пополнение счета</li>
         *   <li>transfer - перевод между счетами</li>
         *   <li>payment - платеж</li>
         * </ul></p>
         *
         * @see jakarta.validation.constraints.NotBlank
         * @see jakarta.validation.constraints.Pattern
         */
        @NotBlank(message = "Transaction type is required")
        @Pattern(regexp = "^(withdrawal|deposit|transfer|payment)$",
                message = "Transaction type must be one of: withdrawal, deposit, transfer, payment")
        String transaction_type,

        /**
         * Категория мерчанта.
         *
         * <p>Должна быть одной из следующих категорий:
         * <ul>
         *   <li>utilities - коммунальные услуги</li>
         *   <li>online - онлайн покупки</li>
         *   <li>other - другое</li>
         *   <li>entertainment - развлечения</li>
         *   <li>travel - путешествия</li>
         *   <li>grocery - продукты</li>
         * </ul></p>
         *
         * @see jakarta.validation.constraints.NotBlank
         * @see jakarta.validation.constraints.Pattern
         */
        @NotBlank(message = "Merchant category is required")
        @Pattern(regexp = "^(utilities|online|other|entertainment|travel|grocery)$",
                message = "Merchant category must be one of: utilities, online, other, entertainment, travel, grocery")
        String merchant_category,

        /**
         * Географическое расположение транзакции.
         *
         * <p>Строка, описывающая местоположение, где была совершена транзакция.
         * Например: "New York", "London", "Tokyo"</p>
         *
         * @see jakarta.validation.constraints.NotBlank
         */
        @NotBlank(message = "Location is required")
        String location,

        /**
         * Тип устройства, использованного для транзакции.
         *
         * <p>Описывает устройство, с помощью которого была совершена транзакция.
         * Например: "mobile", "web", "atm", "pos"</p>
         *
         * @see jakarta.validation.constraints.NotBlank
         */
        @NotBlank(message = "Device used is required")
        @NotNull(message = "Device used is required")
        String device_used,

        /**
         * Канал оплаты.
         *
         * <p>Должен быть одним из следующих значений:
         * <ul>
         *   <li>card - банковская карта</li>
         *   <li>ACH - автоматическая клиринговая палата</li>
         *   <li>wire_transfer - банковский перевод</li>
         *   <li>UPI - универсальный платежный интерфейс</li>
         * </ul></p>
         *
         * @see jakarta.validation.constraints.NotBlank
         * @see jakarta.validation.constraints.Pattern
         */
        @NotBlank(message = "Payment channel is required")
        @Pattern(regexp = "^(card|ACH|wire_transfer|UPI)$",
                message = "Payment channel must be one of: card, ACH, wire_transfer, UPI")
        String payment_channel,

        /**
         * IP адрес устройства.
         *
         * <p>Должен быть валидным IPv4 адресом.
         * Например: "192.168.1.1", "10.0.0.1"</p>
         *
         * @see jakarta.validation.constraints.NotBlank
         * @see jakarta.validation.constraints.Pattern
         */
        @NotBlank(message = "IP address is required")
        @Pattern(regexp = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$",
                message = "Invalid IP address format")
        String ip_address,

        /**
         * Хэш устройства.
         *
         * <p>8-символьная строка, состоящая из заглавных букв и цифр.
         * Используется для идентификации устройства.</p>
         *
         * @see jakarta.validation.constraints.NotBlank
         * @see jakarta.validation.constraints.Pattern
         */
        @NotBlank(message = "Device hash is required")
        @Pattern(regexp = "^[A-Z0-9]{8}$", message = "Device hash must be 8 characters [A-Z0-9]")
        String device_hash
) {
}
