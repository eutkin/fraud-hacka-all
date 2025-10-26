package com.github.eutkin.sakuga.income;

import com.github.eutkin.sakuga.income.postgres.TransactionRecord;
import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.OffsetStrategy;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.messaging.Acknowledgement;
import jakarta.inject.Singleton;
import lombok.extern.log4j.Log4j2;
import org.apache.kafka.clients.consumer.ConsumerRecord;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.UUID;

import static com.github.eutkin.sakuga.Logging.TRANSACTION_MARKER;
import static com.github.eutkin.sakuga.Logging.logging;

@Singleton
@Log4j2
public class IncomeEventHandler {

    private final BulkWriter writer;

    public IncomeEventHandler(BulkWriter writer) {
        this.writer = writer;
    }

    @KafkaListener(
            groupId = "transaction-api-group",
            batch = true,
            offsetStrategy = OffsetStrategy.DISABLED
    )
    @Topic("${income.event.consumer.topic}")
    public void receive(
            List<ConsumerRecord<String, byte[]>> records,
            Acknowledgement ack
    ) {
        final var batchId = UUID.randomUUID().toString();
        logging("consume new batch transactions")
                .with("batch_id", batchId)
                .with("batch_size", records.size())
                .level(log.atDebug())
                .withMarker(TRANSACTION_MARKER);

        List<TransactionRecord> transactionRecords = records
                .stream()
                .map(cr -> {
                    final var binaryTimestamp = cr.headers().lastHeader("timestamp").value();
                    long timestamp = ByteBuffer.wrap(binaryTimestamp).getLong();
                    return new TransactionRecord(cr.key(), timestamp, cr.value());
                }).toList();
        try {
            logging("prepare insert batch")
                    .with("batch_id", batchId)
                    .with("batch_size", records.size())
                    .level(log.atDebug())
                    .withMarker(TRANSACTION_MARKER);

            this.writer.insertTransactions(transactionRecords);
            ack.ack();

            logging("commit batch")
                    .with("batch_id", batchId)
                    .with("batch_size", records.size())
                    .level(log.atDebug())
                    .withMarker(TRANSACTION_MARKER);
        } catch (BulkWriteException e) {
            logging("Batch doesn't inserted, got error")
                    .with("batch_id", batchId)
                    .with("batch_size", records.size())
                    .level(log.atError())
                    .withMarker(TRANSACTION_MARKER)
                    .withThrowable(e);
        }
    }
}
