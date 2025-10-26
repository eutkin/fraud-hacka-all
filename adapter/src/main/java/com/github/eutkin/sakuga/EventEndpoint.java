package com.github.eutkin.sakuga;

import com.github.eutkin.sakuga.out.Sender;
import com.github.eutkin.sakuga.transform.Transformer;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;
import org.apache.logging.log4j.message.ObjectMessage;

import java.util.Map;

/**
 * REST контроллер для обработки событий транзакций.
 *
 * <p>Предоставляет REST API endpoint для получения и обработки запросов на события.
 * Контроллер принимает HTTP POST запросы на /v1/event, валидирует входящие данные,
 * трансформирует их и отправляет через систему обработки событий.</p>
 *
 * <p>Контроллер помечен аннотацией {@link Controller} с префиксом "/v1", что означает,
 * что все методы будут доступны по пути "/v1/...".</p>
 *
 * @author eutkin
 * @version 0.1
 * @since 1.0
 * @see Controller
 * @see Log4j2
 */
@Controller("/v1")
@Log4j2
public class EventEndpoint {

    private final Transformer transformer;
    private final Sender sender;

    /**
     * Конструктор контроллера событий.
     *
     * <p>Инициализирует контроллер с необходимыми зависимостями для трансформации
     * и отправки событий.</p>
     *
     * @param transformer трансформер для преобразования входящих запросов, не должен быть null
     * @param sender отправитель событий для передачи обработанных данных, не должен быть null
     * @see Transformer
     * @see Sender
     */
    public EventEndpoint(Transformer transformer, Sender sender) {
        this.transformer = transformer;
        this.sender = sender;
    }

    /**
     * Обрабатывает входящий запрос на событие.
     *
     * <p>Этот метод принимает HTTP POST запрос с телом в формате JSON, соответствующим
     * структуре {@link Request}. Запрос валидируется с помощью аннотаций Jakarta Validation,
     * трансформируется с помощью {@link Transformer} и отправляется через {@link Sender}.</p>
     *
     * <p>Метод помечен аннотацией {@link Post} с путем "/event", что означает,
     * что он будет доступен по адресу POST /v1/event.</p>
     *
     * <p>Входящий запрос помечен аннотациями {@link Body} и {@link Valid}, что указывает
     * Micronaut на необходимость десериализации тела запроса в объект и его валидации.</p>
     *
     * @param request входящий запрос, должен быть валидным, не должен быть null
     * @see Post
     * @see Body
     * @see Valid
     * @see Request
     * @see Transformer#transform(Request)
     * @see Sender#send(Map)
     */
    @Post("/event")
    public HttpResponse<?> consume(@Body @Valid Request request) {
        log.trace(new ObjectMessage(request));
        final var out = this.transformer.transform(request);
        this.sender.send(out);
        return HttpResponse.created(out.get("id"));
    }

}
