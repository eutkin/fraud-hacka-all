package com.github.eutkin.sakuga.state.internal.bootstrap;

import com.github.eutkin.sakuga.domain.Attribute;
import com.github.eutkin.sakuga.logging.Logging;
import com.github.eutkin.sakuga.state.AttributeState;
import io.micronaut.context.annotation.BootstrapContextCompatible;
import io.micronaut.context.annotation.Requires;
import io.micronaut.context.annotation.Value;
import io.micronaut.core.type.Argument;
import io.micronaut.scheduling.annotation.Scheduled;
import io.micronaut.serde.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.inject.Singleton;
import lombok.extern.log4j.Log4j2;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static com.github.eutkin.sakuga.logging.Logging.logging;

@Log4j2
@BootstrapContextCompatible
@Singleton
@Requires(property = "state.attribute.endpoint")
public class RefreshableAttributeState implements AttributeState, AutoCloseable {

    private final AtomicReference<List<Attribute>> attributesRef =
            new AtomicReference<>(List.of());

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private final ObjectMapper mapper;

    private final String attributeEndpoint;

    public RefreshableAttributeState(ObjectMapper mapper, @Value("${state.attribute.endpoint}") String attributeEndpoint) {
        this.mapper = mapper;
        this.attributeEndpoint = attributeEndpoint;
    }


    @Override
    public List<Attribute> attributes() {
        return this.attributesRef.get();
    }

    @PostConstruct
    public void init() throws Exception {
        this.shadowUpdate();
    }

    @Scheduled(fixedRate = "10s")
    public void update() throws Exception {
        this.shadowUpdate();
    }

    private void shadowUpdate() throws Exception {
        final var request = HttpRequest
                .newBuilder()
                .method("GET", HttpRequest.BodyPublishers.noBody())
                .uri(URI.create(this.attributeEndpoint))
                .build();
        var success = false;
        byte count = 0;
        while (!success) {
            count++;
            if (count > 5) {
                throw new Exception("No count, sorry");
            }
            HttpResponse<byte[]> response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() == 200) {
                logging("Success read attributes from remote server")
                        .with("status", response.statusCode())
                        .with("url", response.uri())
                        .with("try-count", count)
                        .level(log.atDebug())
                        .withMarker(Logging.ATTRIBUTE_MARKER);
                List<Attribute> list = mapper.readValue(response.body(), Argument.of(List.class, Attribute.class));
                this.attributesRef.set(list);
                success = true;
            } else {
                logging("Cannot read rules from remote server")
                        .with("status", response.statusCode())
                        .with("url", response.uri())
                        .with("try-count", count)
                        .level(log.atDebug())
                        .withMarker(Logging.ATTRIBUTE_MARKER);
                Thread.sleep(1000 * count);
            }
        }
    }

    @PreDestroy
    @Override
    public void close() throws Exception {
        this.httpClient.shutdown();
        this.httpClient.awaitTermination(Duration.ofSeconds(1));
        this.httpClient.close();
    }
}
