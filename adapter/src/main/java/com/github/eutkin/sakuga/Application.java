package com.github.eutkin.sakuga;

import io.micronaut.runtime.Micronaut;

/**
 * Точка входа в приложение Sakuga Transaction Adapter.
 *
 * <p>Этот класс запускает Micronaut приложение, которое служит адаптером для обработки
 * транзакционных данных и их дальнейшей отправки в систему обработки.</p>
 *
 * <p>Приложение принимает HTTP POST запросы на endpoint /v1/event, валидирует входящие данные,
 * трансформирует их и отправляет в Kafka топик для дальнейшей обработки.</p>
 *
 * @author eutkin
 * @version 0.1
 * @since 1.0
 */
public class Application {

    /**
     * Метод запуска приложения.
     *
     * <p>Инициализирует и запускает Micronaut приложение с использованием контекста класса Application.</p>
     *
     * @param args аргументы командной строки, передаваемые в приложение
     * @see io.micronaut.runtime.Micronaut#run(Class, String...)
     */
    public static void main(String[] args) {
        Micronaut
                .build(args)
                .eagerInitSingletons(true)
                .mainClass(Application.class)
                .start();
    }
}
