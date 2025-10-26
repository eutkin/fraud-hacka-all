package com.github.eutkin.sakuga.income;

import com.github.eutkin.sakuga.domain.Attribute;
import com.github.eutkin.sakuga.domain.Rule;
import com.github.eutkin.sakuga.income.rule.RuleEngine;
import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.OffsetReset;
import io.micronaut.configuration.kafka.annotation.OffsetStrategy;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.configuration.kafka.exceptions.KafkaListenerException;
import io.micronaut.configuration.kafka.exceptions.KafkaListenerExceptionHandler;
import io.micronaut.context.annotation.Value;
import io.micronaut.messaging.Acknowledgement;
import jakarta.inject.Singleton;
import lombok.extern.log4j.Log4j2;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.StreamSupport;

import static com.github.eutkin.sakuga.logging.Logging.TRANSACTION_MARKER;
import static com.github.eutkin.sakuga.logging.Logging.logging;

@Singleton
@Log4j2
public class IncomeEventConsumer implements KafkaListenerExceptionHandler {


    private final RuleEngine ruleEngine;

    private final Producer<String, Map<String, Object>> eventProducer;

    private final String outcomeTopic;


    private final Duration produceTimeout;

    public IncomeEventConsumer(
            RuleEngine ruleEngine,
            Producer<String, Map<String, Object>> eventProducer,
            @Value("${outcome.event.producer.topic}")String outcomeTopic,
            @Value("${outcome.event.produce.timeout:100ms}")  Duration produceTimeout
    ) {
        this.ruleEngine = ruleEngine;
        this.eventProducer = eventProducer;
        this.outcomeTopic = outcomeTopic;
        this.produceTimeout = produceTimeout;
    }

    @KafkaListener(
            groupId = "correlator-group",
            batch = true,
            threadsValue = "${income.event.consumer.thread_count:1}",
            offsetStrategy = OffsetStrategy.DISABLED,
            offsetReset = OffsetReset.LATEST
    )
    @Topic("${income.event.consumer.topic}")
    public void receive(
            List<ConsumerRecord<String, Map<String, Object>>> records,
            Acknowledgement ack
    ) {
        logging("consume batch").level(log.atDebug());

        final var callbacks = new CompletableFuture<?>[records.size()];
        for (int i = 0; i < records.size(); i++) {
            var record = records.get(i);
            // здесь нужно убедиться, что Map изменяема, но пока это опустим, так как Jackson использует HashMap
            final var event = record.value();
            Optional<Rule> result = this.ruleEngine.run(event);
            result.ifPresent(rule -> {
                event.put(Attribute.MAIN_RULE_ID, rule.id());
            });

            final var outcomeRecord = new ProducerRecord<>(
                    this.outcomeTopic,
                    record.partition(),
                    record.key(),
                    event
            );
            Header timestampHeader = record.headers().lastHeader("timestamp");
            if (timestampHeader != null) {
                outcomeRecord.headers().add("timestamp", timestampHeader.value());
            }

            CompletableFuture<Object> waiting = new CompletableFuture<>();

            if (log.isDebugEnabled()) {
                final var logR = logging("send transaction to next topic")
                        .with("id", record.key());
                result.ifPresent(rule -> logR.with("main_rule_id", rule));
                logR.level(log.atDebug());
            }

            this.eventProducer.send(outcomeRecord, (metadata, exception) -> {
                if (exception != null) {
                    waiting.completeExceptionally(exception);
                } else {
                    waiting.complete(metadata);
                }
            });
            callbacks[i] = waiting;
        }

        try {
            CompletableFuture.allOf(callbacks).get(
                    this.produceTimeout.toMillis(),
                    TimeUnit.MILLISECONDS
            );
            this.eventProducer.flush();
            ack.ack();
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            logging("Catching the exception when the batch was handled")
                    .level(log.atError())
                    .withMarker(TRANSACTION_MARKER)
                    .withThrowable(e);
        }

    }

    @Override
    public void handle(KafkaListenerException exception) {
        final var ids = exception
                .getConsumerRecords()
                .stream()
                .flatMap(i -> StreamSupport.stream(i.spliterator(), false))
                .map(ConsumerRecord::key)
                .map(Objects::toString)
                .toList();
        logging("Error process transaction")
                .with("ids", ids)
                .level(log.atError())
                .withThrowable(exception);

    }
}
