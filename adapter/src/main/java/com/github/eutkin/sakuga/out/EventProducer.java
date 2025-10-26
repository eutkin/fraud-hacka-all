package com.github.eutkin.sakuga.out;

import io.micronaut.configuration.kafka.annotation.KafkaClient;
import io.micronaut.configuration.kafka.annotation.KafkaKey;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.context.annotation.Requires;
import io.micronaut.messaging.annotation.MessageBody;
import io.micronaut.messaging.annotation.MessageHeader;

import java.util.Map;

/**
 * Kafka клиент для отправки транзакционных данных.
 *
 * <p>Этот интерфейс определяет метод для отправки трансформированных транзакционных данных
 * в Kafka топик. Интерфейс использует аннотации Micronaut Kafka для автоматической
 * генерации реализации клиента.</p>
 *
 * <p>Интерфейс помечен аннотацией {@link KafkaClient}, что указывает Micronaut на необходимость
 * создания Kafka клиента. Аннотация {@link Requires} с параметром property гарантирует,
 * что этот bean будет создан только если в конфигурации задано свойство "outcome.producer.topic".</p>
 *
 * @author eutkin
 * @version 0.1
 * @since 1.0
 * @see KafkaClient
 * @see Requires
 */
@KafkaClient(
        acks = KafkaClient.Acknowledge.ONE
)
@Requires(property = "outcome.producer.topic")
public interface EventProducer {

    /**
     * Отправляет транзакционные данные в Kafka топик.
     *
     * <p>Этот метод отправляет Map<String, Object> с транзакционными данными в Kafka топик,
     * определенный в конфигурации приложения свойством "outcome.producer.topic".</p>
     *
     * <p>Метод использует аннотацию {@link Topic} для указания топика назначения,
     * {@link KafkaKey} для указания ключа сообщения и {@link MessageBody} для указания тела сообщения.</p>
     *
     * @param id идентификатор сообщения, используется как ключ в Kafka, не должен быть null
     * @param transaction Map<String, Object> с транзакционными данными, не должна быть null
     * @see Topic
     * @see KafkaKey
     * @see MessageBody
     */
    @Topic("${outcome.producer.topic}")
    void send(@KafkaKey String id, @MessageHeader("timestamp") Long timestamp, @MessageBody Map<String, Object> transaction);

}
