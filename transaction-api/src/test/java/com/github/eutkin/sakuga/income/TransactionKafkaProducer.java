package com.github.eutkin.sakuga.income;

import io.micronaut.configuration.kafka.annotation.KafkaClient;
import io.micronaut.configuration.kafka.annotation.KafkaKey;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.context.annotation.Requires;
import io.micronaut.messaging.annotation.MessageBody;
import io.micronaut.messaging.annotation.MessageHeader;

import java.util.Map;

@KafkaClient(
        id = "event_producer",
        acks = KafkaClient.Acknowledge.ONE
)
@Requires(property = "outcome.producer.topic")
public interface TransactionKafkaProducer {

    @Topic("${outcome.producer.topic}")
    void send(@KafkaKey String id, @MessageHeader("timestamp") long timestamp, @MessageBody Map<String, Object> transaction);

}
