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
import java.time.Year;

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
    private static final String CT_JSON = "application/json; charset=UTF-8";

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
        HttpResponse<String> response = sendGetMovies();

        assertEquals(200, response.statusCode());
        assertJsonContentType(response);

        assertEquals("[]", response.body().trim(), "При пустом хранилище ожидается пустой JSON-массив");
    }

    @Test
    void postMovies_whenValidMovie_returnsCreatedMovie() throws Exception {
        JsonObject movie = postMovie("Интерстеллар", 2014);

        assertNotNull(movie.get("id"), "Созданный фильм должен содержать ID");

        assertTrue(movie.get("id").isJsonPrimitive() && movie.get("id").getAsJsonPrimitive().isNumber(), "ID фильма должен быть числом");

        assertEquals("Интерстеллар", movie.get("title").getAsString());
        assertEquals(2014, movie.get("year").getAsInt());
    }

    @Test
    void getMovies_whenNotEmpty_returnsMovies() throws Exception {
        JsonObject firstMovie = postMovie("Интерстеллар", 2014);
        JsonObject secondMovie = postMovie("Начало", 2010);

        HttpResponse<String> response = sendGetMovies();

        assertEquals(200, response.statusCode());
        assertJsonContentType(response);

        JsonArray movies = JsonParser.parseString(response.body()).getAsJsonArray();

        assertEquals(2, movies.size());
        assertTrue(movies.contains(firstMovie));
        assertTrue(movies.contains(secondMovie));
    }

    @Test
    void postMovies_whenTitleIsEmpty_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPostMovie("", 2014));
    }

    @Test
    void postMovies_whenTitleIsTooLong_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPostMovie("A".repeat(101), 2014));
    }

    @Test
    void postMovies_whenYearIsTooEarly_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPostMovie("Интерстеллар", 1887));
    }

    @Test
    void postMovies_whenYearIsTooLate_returnsUnprocessableEntity() throws Exception {
        int invalidYear = Year.now().getValue() + 2;

        assertValidationError(sendPostMovie("Интерстеллар", invalidYear));
    }

    @Test
    void postMovies_whenContentTypeIsInvalid_returnsUnsupportedMediaType() throws Exception {
        HttpResponse<String> response = sendPost("""
                {"title":"Интерстеллар","year":2014}
                """, "text/plain");

        assertErrorResponse(response, 415);
        assertTrue(store.getAll().isEmpty());
    }

    @Test
    void postMovies_whenJsonIsInvalid_returnsBadRequest() throws Exception {
        HttpResponse<String> response = sendPost("{\"title\":\"Интерстеллар\"", "application/json");

        assertErrorResponse(response, 400);
        assertTrue(store.getAll().isEmpty());
    }


    private JsonObject postMovie(String title, int year) throws Exception {
        HttpResponse<String> response = sendPostMovie(title, year);

        assertEquals(201, response.statusCode());
        assertJsonContentType(response);

        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private void assertJsonContentType(HttpResponse<String> response) {
        assertEquals(CT_JSON, response.headers().firstValue("Content-Type").orElse(""));
    }

    private HttpResponse<String> sendGetMovies() throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/movies")).timeout(Duration.ofSeconds(5)).GET().build();

        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> sendPostMovie(String title, int year) throws Exception {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("title", title);
        requestBody.addProperty("year", year);

        return sendPost(requestBody.toString(), "application/json");
    }


    private HttpResponse<String> sendPost(String body, String contentType) throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/movies")).timeout(Duration.ofSeconds(5)).header("Content-Type", contentType).POST(HttpRequest.BodyPublishers.ofString(body)).build();

        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private JsonObject assertErrorResponse(HttpResponse<String> response, int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode());
        assertJsonContentType(response);

        JsonObject error = JsonParser.parseString(response.body()).getAsJsonObject();

        assertNotNull(error.get("error"));

        return error;
    }

    private void assertValidationError(HttpResponse<String> response) {
        JsonObject error = assertErrorResponse(response, 422);

        JsonArray details = error.getAsJsonArray("details");

        assertNotNull(details);
        assertTrue(details.size() > 0);
        assertTrue(store.getAll().isEmpty());
    }

}