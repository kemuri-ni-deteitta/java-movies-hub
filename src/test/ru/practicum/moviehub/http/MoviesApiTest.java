package ru.practicum.moviehub.http;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Интеграционные тесты HTTP API приложения Movie Hub.
 *
 * <p>Проверяют соблюдение контракта API посредством
 * реальных HTTP-запросов к серверу.
 */
public class MoviesApiTest {

    @BeforeAll
    static void beforeAll() {

    }

    @BeforeEach
    void beforeEach() {

    }

    @AfterAll
    static void afterAll() {

    }

    @Test
    void getMovies_whenEmpty_returnsEmptyArray() throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/movies"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        assertEquals(200, response.statusCode(),
                "GET /movies должен возвращать статус 200");

        String contentType = response.headers()
                .firstValue("Content-Type")
                .orElse("");

        assertEquals("application/json; charset=UTF-8", contentType,
                "Ответ должен содержать корректный Content-Type");

        assertEquals("[]", response.body().trim(),
                "При пустом хранилище ожидается пустой JSON-массив");
    }
}