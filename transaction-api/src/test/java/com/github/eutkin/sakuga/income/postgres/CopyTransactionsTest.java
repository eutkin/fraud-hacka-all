package com.github.eutkin.sakuga.income.postgres;

import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@MicronautTest
@Disabled
@Log4j2
public class CopyTransactionsTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    // Внедряем через DI — Micronaut создаст его через фабрику ниже
    private final CopyTransactions copyTransactions;

    public CopyTransactionsTest(CopyTransactions inserter) {
        this.copyTransactions = inserter;
    }

    @BeforeAll
    static void initDatabase() throws Exception {
        try (
                Connection conn = DriverManager.getConnection(
                        postgres.getJdbcUrl(),
                        postgres.getUsername(),
                        postgres.getPassword()
                );
                Statement stmt = conn.createStatement()
        ) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS public.transaction (
                        id                    UUID        NOT NULL PRIMARY KEY,
                        timestamp             TIMESTAMP   NOT NULL,
                        additional_properties JSONB
                    )
                    """);
        } catch (SQLException ex) {
            log.error(ex);
            throw ex;
        }
    }

    @Test
    void testInsertBatch_success() throws Exception {
        // Arrange
        long now = System.currentTimeMillis();
        List<TransactionRecord> batch = List.of(
                new TransactionRecord("123e4567-e89b-12d3-a456-426614174000", now, "{\"amount\":100.0}".getBytes()),
                new TransactionRecord("123e4567-e89b-12d3-a456-426614174001", now - 1000, "{\"amount\":200.0}".getBytes())
        );

        // Act
        this.copyTransactions.insertTransactions(batch);

        // Assert
        try (Connection conn = postgres.createConnection("");
             var rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM transaction")) {
            rs.next();
            assertThat(rs.getInt(1)).isEqualTo(2);
        }
    }


}