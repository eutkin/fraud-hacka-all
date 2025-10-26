package com.github.eutkin.sakuga.out;

import io.micronaut.context.annotation.Requires;
import jakarta.inject.Singleton;
import lombok.extern.log4j.Log4j2;
import org.apache.logging.log4j.message.ObjectMessage;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

import static com.github.eutkin.sakuga.logging.Logging.logging;

/**
 * Стандартная реализация интерфейса {@link Sender}.
 *
 * <p>Этот класс предоставляет реализацию отправки трансформированных данных
 * через Kafka с использованием {@link EventProducer}.</p>
 *
 * <p>Класс помечен аннотацией {@link Singleton}, что делает его singleton bean'ом
 * в контексте Micronaut.
 *
 * <p>Аннотация {@link Requires} с параметром bean = EventProducer.class гарантирует,
 * что этот bean будет создан только если в контексте доступен {@link EventProducer}.</p>
 *
 * @author eutkin
 * @version 0.1
 * @since 1.0
 * @see Sender
 * @see EventProducer
 * @see Singleton
 * @see Log4j2
 * @see Requires
 */
@Singleton
@Log4j2
@Requires(bean = EventProducer.class)
public class EventSender implements Sender {

    private final EventProducer eventProducer;

    public EventSender(EventProducer eventProducer) {
        this.eventProducer = eventProducer;
    }

    /**
     * Отправляет трансформированные данные через Kafka.
     *
     * <p>Этот метод принимает Map<String, Object> с трансформированными данными,
     * извлекает из неё идентификатор сообщения и отправляет данные через {@link EventProducer}.</p>
     *
     * <p>Перед отправкой данные логируются на уровне TRACE с использованием {@link ObjectMessage}.</p>
     *
     * @param out Map<String, Object> с трансформированными данными для отправки, не должен быть null
     * @throws IllegalArgumentException если входной параметр null или не содержит ключ "id"
     * @see EventProducer#send(String, Long, Map)
     * @see ObjectMessage
     */
    public void send(Map<String, Object> out) {
        logging("send transaction to next topic")
                .with("id", out.get("id"))
                .level(log.atDebug());

        Long timestamp = extractTimestampAndToEpocMill(out);
        this.eventProducer.send(out.get("id").toString(), timestamp,  out);
    }

    private static Long extractTimestampAndToEpocMill(Map<String, Object> out) {
        Object incomeTimestamp = out.get("timestamp");
        if (incomeTimestamp instanceof OffsetDateTime) {
            return ((OffsetDateTime) incomeTimestamp).toEpochSecond() * 1000;
        }
        return 0L;
    }
}
