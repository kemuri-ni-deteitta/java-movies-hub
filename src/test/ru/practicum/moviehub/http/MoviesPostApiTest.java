package ru.practicum.moviehub.http;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;
import java.time.Year;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Интеграционные тесты добавления фильмов
 * и валидации входящих данных.
 */
public class MoviesPostApiTest extends BaseMoviesApiTest {

    @Test
    void postMovies_whenValidMovie_returnsCreatedMovie() throws Exception {
        JsonObject movie = postMovie("Интерстеллар", 2014);

        assertNotNull(movie.get("id"),
                "Созданный фильм должен содержать ID");

        assertTrue(movie.get("id").isJsonPrimitive()
                        && movie.get("id").getAsJsonPrimitive().isNumber(),
                "ID фильма должен быть числом");

        assertEquals("Интерстеллар", movie.get("title").getAsString());
        assertEquals(2014, movie.get("year").getAsInt());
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
        HttpResponse<String> response = sendPost(
                """
                {"title":"Интерстеллар","year":2014}
                """,
                "text/plain"
        );

        assertErrorResponse(response, 415);
        assertStoreEmpty();
    }

    @Test
    void postMovies_whenJsonIsInvalid_returnsBadRequest() throws Exception {
        HttpResponse<String> response = sendPost(
                "{\"title\":\"Интерстеллар\"",
                "application/json"
        );

        assertErrorResponse(response, 400);
        assertStoreEmpty();
    }

    private void assertValidationError(HttpResponse<String> response) {
        JsonObject error = assertErrorResponse(response, 422);

        JsonArray details = error.getAsJsonArray("details");

        assertNotNull(details);
        assertTrue(details.size() > 0);
        assertStoreEmpty();
    }
}