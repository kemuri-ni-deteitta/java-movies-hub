package ru.practicum.moviehub.http;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import ru.practicum.moviehub.store.MoviesStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Общая инфраструктура интеграционных тестов Movie Hub.
 *
 * <p>Управляет жизненным циклом сервера, обеспечивает
 * изоляцию тестовых данных и отправку HTTP-запросов.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseMoviesApiTest {

    private static final int PORT = 8080;
    private static final String BASE_URL = "http://localhost:" + PORT;
    private static final String CT_JSON = "application/json; charset=UTF-8";

    private MoviesServer server;
    private HttpClient client;
    private MoviesStore store;

    @BeforeAll
    void beforeAll() {
        store = new MoviesStore();

        server = new MoviesServer(store, PORT);
        server.start();

        client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    }

    @BeforeEach
    void beforeEach() {
        store.clear();
    }

    @AfterAll
    void afterAll() {
        if (server != null) {
            server.stop();
        }

        if (client != null) {
            client.close();
        }
    }

    protected HttpResponse<String> sendGet(String path) throws Exception {
        return sendRequestWithoutBody("GET", path);
    }

    protected HttpResponse<String> sendDelete(String path) throws Exception {
        return sendRequestWithoutBody("DELETE", path);
    }

    protected HttpResponse<String> sendGetMovies() throws Exception {
        return sendGet("/movies");
    }

    protected HttpResponse<String> sendRequestWithoutBody(String method, String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + path)).timeout(Duration.ofSeconds(5)).method(method, HttpRequest.BodyPublishers.noBody()).build();

        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    protected HttpResponse<String> sendPost(String body, String contentType) throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/movies")).timeout(Duration.ofSeconds(5)).header("Content-Type", contentType).POST(HttpRequest.BodyPublishers.ofString(body)).build();

        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    protected HttpResponse<String> sendPostMovie(String title, int year) throws Exception {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("title", title);
        requestBody.addProperty("year", year);

        return sendPost(requestBody.toString(), "application/json");
    }

    protected JsonObject postMovie(String title, int year) throws Exception {
        HttpResponse<String> response = sendPostMovie(title, year);

        return assertJsonResponse(response, 201).getAsJsonObject();
    }

    protected void assertJsonContentType(HttpResponse<String> response) {
        assertEquals(CT_JSON, response.headers().firstValue("Content-Type").orElse(""));
    }

    /**
     * Проверяет HTTP-статус и тип содержимого ответа,
     * после чего преобразует его тело в JSON.
     *
     * @param response       полученный HTTP-ответ
     * @param expectedStatus ожидаемый HTTP-статус
     * @return JSON-представление тела ответа
     */
    protected JsonElement assertJsonResponse(HttpResponse<String> response, int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode());
        assertJsonContentType(response);

        return JsonParser.parseString(response.body());
    }

    protected JsonObject assertErrorResponse(HttpResponse<String> response, int expectedStatus, String expectedMessage) {
        JsonObject error = assertJsonResponse(response, expectedStatus).getAsJsonObject();

        JsonElement message = error.get("error");

        assertNotNull(message);
        assertTrue(message.isJsonPrimitive() && message.getAsJsonPrimitive().isString());

        assertEquals(expectedMessage, message.getAsString());

        return error;
    }

    protected void assertStoreEmpty() {
        assertTrue(store.getAll().isEmpty(), "Хранилище должно оставаться пустым");
    }
}