package com.github.eutkin.sakuga.transform;

import com.github.eutkin.sakuga.Request;
import jakarta.inject.Singleton;
import lombok.extern.log4j.Log4j2;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.github.eutkin.sakuga.logging.Logging.logging;
import static java.time.ZoneOffset.UTC;

/**
 * Стандартная реализация интерфейса {@link Transformer}.
 *
 * <p>Этот класс предоставляет базовую реализацию трансформации объектов {@link Request}
 * в Map<String, Object> для последующей отправки через систему обработки событий.</p>
 *
 * <p>Класс помечен аннотацией {@link Singleton}, что делает его singleton bean'ом
 * в контексте Micronaut, обеспечивая единственный экземпляр в приложении.</p>
 *
 * @author eutkin
 * @version 0.1
 * @since 1.0
 * @see Transformer
 * @see jakarta.inject.Singleton
 */
@Singleton
@Log4j2
public class DefaultTransformer implements Transformer {

    /**
     * Трансформирует входящий запрос в Map для дальнейшей отправки.
     *
     * <p>Этот метод принимает объект {@link Request} и преобразует его в Map<String, Object>,
     * добавляя уникальный идентификатор к результату. Все поля из входного запроса
     * копируются в результирующую Map с теми же ключами.</p>
     *
     * <p>Результирующая Map содержит следующие ключи:
     * <ul>
     *   <li>id - уникальный идентификатор, генерируемый с помощью UUID</li>
     *   <li>transaction_id - идентификатор транзакции</li>
     *   <li>timestamp - временная метка транзакции</li>
     *   <li>sender_account - счет отправителя</li>
     *   <li>receiver_account - счет получателя</li>
     *   <li>amount - сумма транзакции</li>
     *   <li>transaction_type - тип транзакции</li>
     *   <li>merchant_category - категория мерчанта</li>
     *   <li>location - местоположение транзакции</li>
     *   <li>device_used - тип устройства</li>
     *   <li>payment_channel - канал оплаты</li>
     *   <li>ip_address - IP адрес устройства</li>
     *   <li>device_hash - хэш устройства</li>
     * </ul></p>
     *
     * @param in входящий запрос для трансформации, не должен быть null
     * @return Map<String, Object> с трансформированными данными, включая уникальный идентификатор
     * @throws IllegalArgumentException если входной параметр null
     * @see Request
     * @see UUID#randomUUID()
     */
    @Override
    public Map<String, Object> transform(Request in) {
        final var out = new HashMap<String, Object>();
        String id = UUID.randomUUID().toString();
        out.put("id", id);
        out.put("transaction_id", in.transaction_id());
        out.put("timestamp", OffsetDateTime.of(in.timestamp(), UTC));
        out.put("sender_account", in.sender_account());
        out.put("receiver_account", in.receiver_account());
        out.put("amount", in.amount());
        out.put("transaction_type", in.transaction_type());
        out.put("merchant_category", in.merchant_category());
        out.put("location", in.location());
        out.put("device_used", in.device_used());
        out.put("payment_channel", in.payment_channel());
        out.put("ip_address", in.ip_address());
        out.put("device_hash", in.device_hash());

        logging("Transform transaction")
                .with("id", id)
                .level(log.atDebug());
        return out;
    }
}
