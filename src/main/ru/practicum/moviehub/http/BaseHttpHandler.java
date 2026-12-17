package ru.practicum.moviehub.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Общая основа HTTP-обработчиков, обеспечивающая
 * единообразное формирование ответов API.
 */
public abstract class BaseHttpHandler implements HttpHandler {

    protected static final String CT_JSON =
            "application/json; charset=UTF-8";

    /**
     * Отправляет JSON-ответ в кодировке UTF-8
     * и закрывает поток тела ответа после записи.
     *
     * @param exchange текущий HTTP-обмен
     * @param status код состояния HTTP-ответа
     * @param json готовое JSON-представление данных
     * @throws IOException при ошибке отправки ответа
     */
    protected void sendJson(
            HttpExchange exchange,
            int status,
            String json
    ) throws IOException {
        byte[] responseBytes = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", CT_JSON);
        exchange.sendResponseHeaders(status, responseBytes.length);

        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBytes);
        }
    }

    /**
     * Завершает HTTP-обмен ответом 204 без тела.
     *
     * @param exchange текущий HTTP-обмен
     * @throws IOException при ошибке отправки ответа
     */
    protected void sendNoContent(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", CT_JSON);
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
    }
}