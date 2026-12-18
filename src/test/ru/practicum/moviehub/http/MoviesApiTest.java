package ru.practicum.moviehub.http;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.practicum.moviehub.store.MoviesStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Интеграционные тесты HTTP API приложения Movie Hub.
 *
 * <p>Проверяют соблюдение контракта API посредством
 * реальных HTTP-запросов к серверу.
 */
public class MoviesApiTest {

    private static final String BASE_URL = "http://localhost:8080";

    private static MoviesServer server;
    private static HttpClient client;
    private static MoviesStore store;


    @BeforeAll
    static void beforeAll() {
        store = new MoviesStore();

        server = new MoviesServer(store, 8080);
        server.start();

        client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    }

    @BeforeEach
    void beforeEach() {
        store.clear();
    }

    @AfterAll
    static void afterAll() {
        if (server != null) {
            server.stop();
        }

        if (client != null) {
            client.close();
        }
    }

    @Test
    void getMovies_whenEmpty_returnsEmptyArray() throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/movies")).timeout(Duration.ofSeconds(5)).GET().build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertEquals(200, response.statusCode(), "GET /movies должен возвращать статус 200");

        String contentType = response.headers().firstValue("Content-Type").orElse("");

        assertEquals("application/json; charset=UTF-8", contentType, "Ответ должен содержать корректный Content-Type");

        assertEquals("[]", response.body().trim(), "При пустом хранилище ожидается пустой JSON-массив");
    }

    @Test
    void postMovies_whenValidMovie_returnsCreatedMovie() throws Exception {
        String requestBody = """
                {
                    "title": "Интерстеллар",
                    "year": 2014
                }
                """;

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/movies")).timeout(Duration.ofSeconds(5)).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(requestBody)).build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertEquals(201, response.statusCode(), "POST /movies должен возвращать статус 201");

        assertEquals("application/json; charset=UTF-8", response.headers().firstValue("Content-Type").orElse(""));

        JsonObject movie = JsonParser.parseString(response.body()).getAsJsonObject();

        assertNotNull(movie.get("id"), "Созданный фильм должен содержать ID");

        assertTrue(movie.get("id").isJsonPrimitive() && movie.get("id").getAsJsonPrimitive().isNumber(), "ID фильма должен быть числом");

        assertEquals("Интерстеллар", movie.get("title").getAsString());
        assertEquals(2014, movie.get("year").getAsInt());
    }

    @Test
    void getMovies_whenNotEmpty_returnsMovies() throws Exception {
        JsonObject firstMovie = postMovie("Интерстеллар", 2014);
        JsonObject secondMovie = postMovie("Начало", 2010);

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/movies")).timeout(Duration.ofSeconds(5)).GET().build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertEquals(200, response.statusCode());

        assertEquals("application/json; charset=UTF-8", response.headers().firstValue("Content-Type").orElse(""));

        JsonArray movies = JsonParser.parseString(response.body()).getAsJsonArray();

        assertEquals(2, movies.size(), "Хранилище должно содержать два фильма");

        assertTrue(movies.contains(firstMovie));
        assertTrue(movies.contains(secondMovie));
    }


    private JsonObject postMovie(String title, int year) throws Exception {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("title", title);
        requestBody.addProperty("year", year);

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/movies")).timeout(Duration.ofSeconds(5)).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(requestBody.toString())).build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertEquals(201, response.statusCode());

        return JsonParser.parseString(response.body()).getAsJsonObject();
    }


}