package com.github.eutkin.sakuga.out;

import java.util.Map;

/**
 * Интерфейс для отправки трансформированных данных.
 *
 * <p>Реализации этого интерфейса отвечают за отправку трансформированных данных
 * (в формате Map<String, Object>) через систему обработки событий.</p>
 *
 * @author eutkin
 * @version 0.1
 * @since 1.0
 */
public interface Sender {

    /**
     * Отправляет трансформированные данные.
     *
     * <p>Этот метод принимает Map<String, Object> с трансформированными данными
     * и отправляет их через систему обработки событий (например, Kafka).</p>
     *
     * @param out Map<String, Object> с трансформированными данными для отправки, не должен быть null
     * @throws IllegalArgumentException если входной параметр null
     */
    void send(Map<String, Object> out);
}
