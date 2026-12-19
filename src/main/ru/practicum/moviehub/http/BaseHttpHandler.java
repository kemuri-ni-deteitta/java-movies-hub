package ru.practicum.moviehub.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.google.gson.Gson;
import ru.practicum.moviehub.api.ApiErrorType;
import ru.practicum.moviehub.api.ErrorResponse;

import java.util.List;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.net.URLDecoder;
import java.util.Optional;

/**
 * Общая основа HTTP-обработчиков, обеспечивающая
 * единообразное формирование ответов API.
 */
public abstract class BaseHttpHandler implements HttpHandler {

    protected static final String CT_JSON = "application/json; charset=UTF-8";
    protected final Gson gson = new Gson();

    /**
     * Отправляет JSON-ответ в кодировке UTF-8
     * и закрывает поток тела ответа после записи.
     *
     * @param exchange текущий HTTP-обмен
     * @param status   код состояния HTTP-ответа
     * @param json     готовое JSON-представление данных
     * @throws IOException при ошибке отправки ответа
     */
    protected void sendJson(HttpExchange exchange, int status, String json) throws IOException {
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

    /**
     * Формирует и отправляет ответ об ошибке API.
     *
     * @param exchange текущий HTTP-обмен
     * @param type     тип ошибки, определяющий статус и сообщение
     * @param details  дополнительные причины ошибки
     * @throws IOException при ошибке отправки ответа
     */
    protected void sendError(HttpExchange exchange, ApiErrorType type, List<String> details) throws IOException {
        ErrorResponse error = new ErrorResponse(type.getMessage(), details);

        sendJson(exchange, type.getStatus(), gson.toJson(error));
    }

    /**
     * Отправляет ответ о неподдерживаемом HTTP-методе
     * с перечнем допустимых методов для запрошенного ресурса.
     *
     * @param exchange       текущий HTTP-обмен
     * @param allowedMethods допустимые HTTP-методы
     * @throws IOException при ошибке отправки ответа
     */
    protected void sendMethodNotAllowed(HttpExchange exchange, String allowedMethods) throws IOException {
        exchange.getResponseHeaders().set("Allow", allowedMethods);
        sendError(exchange, ApiErrorType.METHOD_NOT_ALLOWED);
    }


    protected void sendError(HttpExchange exchange, ApiErrorType type) throws IOException {
        sendError(exchange, type, List.of());
    }

    /**
     * Извлекает значение указанного query-параметра из URI запроса.
     *
     * @param exchange      текущий HTTP-обмен
     * @param parameterName название параметра
     * @return значение параметра или пустой Optional при его отсутствии
     * @throws IllegalArgumentException при повторном указании параметра
     *                                  или отсутствии его значения
     */
    protected Optional<String> readQueryParameter(HttpExchange exchange, String parameterName) {
        String query = exchange.getRequestURI().getRawQuery();

        if (query == null || query.isEmpty()) {
            return Optional.empty();
        }

        String result = null;

        for (String parameter : query.split("&")) {
            String[] parts = parameter.split("=", 2);
            String name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);

            if (!name.equals(parameterName)) {
                continue;
            }

            if (result != null || parts.length != 2) {
                throw new IllegalArgumentException("Некорректный параметр " + parameterName);
            }

            result = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
        }

        return Optional.ofNullable(result);
    }

}