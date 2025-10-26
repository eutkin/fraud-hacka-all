package com.github.eutkin.sakuga.outcome;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.log4j.Log4j2;

import javax.sql.DataSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Минималистичный "микросервис" для получения транзакций.
 * <br/>
 * Насчет пагинации не заморачивались.
 */
@Controller("/api/v1/transactions")
@Tag(name = "Transaction", description = "Модуль транзакций")
@Log4j2
public class TransactionEndpoint {

    public static final byte[] COMMA_BYTES = ",".getBytes();
    public static final byte[] LEFT_BRACKET_BYTES = "[".getBytes();
    public static final byte[] RIGHT_BRACKET_BYTES = "]".getBytes();

    private final DataSource connections;

    public TransactionEndpoint(DataSource connections) {
        this.connections = connections;
    }

    @Get(value = "/{id}", produces = MediaType.APPLICATION_JSON)
    public HttpResponse<?> getById(@PathVariable String id) {
        if ("".equals(id)) {
            return HttpResponse.badRequest("id must be not empty");
        }
        try (
                final var connection = this.connections.getConnection();
                final var stmt = connection.prepareStatement(QUERY_TRX_BY_ID)
        ) {
            stmt.setString(1, id);
            try (final var rs = stmt.executeQuery()) {
                if (rs.next()) {
                    final var json = rs.getString(1);
                    return HttpResponse.ok(json);
                }
                return HttpResponse.notFound();
            }
        } catch (SQLException e) {
            log.error(e);
            return HttpResponse.status(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Get(produces = MediaType.APPLICATION_JSON)
    public HttpResponse<byte[]> getAll() {
        try (
                Connection connection = this.connections.getConnection();
                PreparedStatement stmt = connection.prepareStatement(QUERY_ALL_TRX);
                final var rs = stmt.executeQuery()
        ) {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            stream.write(LEFT_BRACKET_BYTES);
            boolean first = true;
            while (rs.next()) {
                if (!first) {
                    stream.write(COMMA_BYTES);
                }
                final var json = rs.getBytes(1);
                stream.write(json);
                first = false;
            }
            stream.write(RIGHT_BRACKET_BYTES);
            return HttpResponse.ok(stream.toByteArray());
        } catch (SQLException | IOException e) {
            log.error(e);
            return HttpResponse.status(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public static final String QUERY_ALL_TRX = """
                select additional_properties 
                from transaction 
                order by timestamp desc, id
                limit 30
            """;
    public static final String QUERY_TRX_BY_ID = """
            select additional_properties 
            from transaction 
            where id = ?
            """;
}