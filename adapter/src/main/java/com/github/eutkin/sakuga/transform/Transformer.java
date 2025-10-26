package com.github.eutkin.sakuga.transform;

import com.github.eutkin.sakuga.Request;

import java.util.Map;

/**
 * Интерфейс для трансформации входящих запросов в формат, пригодный для отправки.
 *
 * <p>Реализации этого интерфейса отвечают за преобразование объектов {@link Request}
 * в Map<String, Object>, который затем может быть отправлен через систему обработки событий.</p>
 *
 * @author eutkin
 * @version 0.1
 * @since 1.0
 */
public interface Transformer {
    
    /**
     * Трансформирует входящий запрос в Map для дальнейшей отправки.
     *
     * <p>Этот метод принимает объект {@link Request} и преобразует его в Map<String, Object>,
     * где ключи представляют собой названия полей, а значения - соответствующие данные.</p>
     *
     * @param in входящий запрос для трансформации, не должен быть null
     * @return Map<String, Object> с трансформированными данными
     * @throws IllegalArgumentException если входной параметр null
     */
    Map<String, Object> transform(Request in);
}
