package com.github.eutkin.sakuga.income.postgres;

import com.github.eutkin.sakuga.income.BulkWriteException;
import com.github.eutkin.sakuga.income.BulkWriter;
import jakarta.inject.Singleton;
import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;

import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Вставка пакета транзакций через временную таблицу с использованием COPY.
 *
 * <p>Выбран именно этот подход по следующим причинам:
 * <ul>
 *   <li><b>Безопасность и атомарность</b>: все операции выполняются в одной транзакции;
 *       при ошибке данные не попадают в основную таблицу.</li>
 *   <li><b>Производительность</b>: COPY позволяет быстро загрузить сырые данные во временную таблицу
 *       без накладных расходов на парсинг SQL или проверку ограничений.</li>
 *   <li><b>Минимизация блокировок</b>: в отличие от bulk-INSERT напрямую в целевую таблицу,
 *       которые удерживают эксклюзивные блокировки на индексы и страницы данных в течение всей вставки,
 *       подход с временной таблицей локализует интенсивную запись во временном пространстве,
 *       а финальный перенос в основную таблицу выполняется быстро и с предсказуемой длительностью блокировки.</li>
 *   <li><b>Изоляция</b>: временная таблица видна только в рамках текущей сессии,
 *       что позволяет безопасно выполнять параллельные загрузки.</li>
 * </ul>
 */
@Singleton
public class CopyTransactions implements BulkWriter {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
                    .withZone(ZoneOffset.UTC);


    private final DataSource connectionPool;

    public CopyTransactions(DataSource connectionPool) {
        this.connectionPool = connectionPool;
    }

    @Override
    public void insertTransactions(List<TransactionRecord> transactions)
            throws BulkWriteException {

        try (
                Connection conn = this.connectionPool.getConnection();
        ) {
            conn.setAutoCommit(false);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("""
                    CREATE TEMP TABLE temp_transaction (
                        id UUID,
                        timestamp TIMESTAMP,
                        additional_properties JSONB
                    ) ON COMMIT DROP
                    """);
            }

            final var pgConn = conn.unwrap(PGConnection.class);
            CopyManager copyManager = new CopyManager((BaseConnection) pgConn);
            conn.setAutoCommit(false);

            String copySql = "COPY temp_transaction (id, timestamp, additional_properties) FROM STDIN WITH (FORMAT text, DELIMITER '|', NULL '\\N')";


            InputStream copyStream = createCopyInputStream(transactions);

            // Выполняем COPY
            long count = copyManager.copyIn(copySql, copyStream);
            if (count != transactions.size()) {
                throw new BulkWriteException("COPY inserted " + count + " rows, expected " + transactions.size());
            }

            try (var ps = conn.prepareStatement("""
                INSERT INTO transaction (id, timestamp, additional_properties)
                SELECT id, timestamp, additional_properties FROM temp_transaction
                ON CONFLICT (id) DO NOTHING
                """)) {
                ps.executeUpdate();
            }
            conn.commit();

        } catch (SQLException | IOException e) {
            throw new BulkWriteException(e.getMessage(), e);
        }
    }

    private InputStream createCopyInputStream(List<TransactionRecord> transactions) {
        return new ByteArrayInputStream(
                transactions.stream()
                        .map(this::toCopyLine)
                        .collect(Collectors.joining("\n", "", "\n"))
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
    }

    private String toCopyLine(TransactionRecord tx) {
        String jsonStr = tx.content() == null || tx.content().length == 0
                ? "{}"
                : new String(tx.content(), java.nio.charset.StandardCharsets.UTF_8);

        String tsStr = TIMESTAMP_FORMATTER.format(Instant.ofEpochMilli(tx.timestamp()));
        return escapeField(tx.id()) + "|" +
                tsStr + "|" +
                escapeField(jsonStr);
    }

    private static String escapeField(String value) {
        if (value == null) return "\\N";
        return value.replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

}
