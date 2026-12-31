package ru.practicum.moviehub.http;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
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

        assertNotNull(movie.get("id"), "Созданный фильм должен содержать ID");

        assertTrue(movie.get("id").isJsonPrimitive() && movie.get("id").getAsJsonPrimitive().isNumber(), "ID фильма должен быть числом");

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
        HttpResponse<String> response = sendPost("""
                {"title":"Интерстеллар","year":2014}
                """, "text/plain");

        assertErrorResponse(response, 415, "Неподдерживаемый тип содержимого");
        assertStoreEmpty();
    }

    @Test
    void postMovies_whenJsonIsInvalid_returnsBadRequest() throws Exception {
        HttpResponse<String> response = sendPost("{\"title\":\"Интерстеллар\"", "application/json");

        assertErrorResponse(response, 400, "Некорректный JSON");
        assertStoreEmpty();
    }

    @Test
    void postMovies_whenMinimumValuesAreUsed_returnsCreatedMovie() throws Exception {
        JsonObject movie = postMovie("A", 1888);

        assertEquals("A", movie.get("title").getAsString());
        assertEquals(1888, movie.get("year").getAsInt());
    }

    @Test
    void postMovies_whenMaximumValuesAreUsed_returnsCreatedMovie() throws Exception {
        String title = "A".repeat(100);
        int year = Year.now().getValue() + 1;

        JsonObject movie = postMovie(title, year);

        assertEquals(title, movie.get("title").getAsString());
        assertEquals(year, movie.get("year").getAsInt());
    }

    @Test
    void postMovies_whenTitleIsBlank_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPostMovie("   ", 2014));
    }

    @Test
    void postMovies_whenTitleIsMissing_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPost("""
                {"year":2014}
                """, "application/json"));
    }

    @Test
    void postMovies_whenTitleIsNumber_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPost("""
                {"title":123,"year":2014}
                """, "application/json"));
    }

    @Test
    void postMovies_whenTitleIsNull_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPost("""
                {"title":null,"year":2014}
                """, "application/json"));
    }

    @Test
    void postMovies_whenYearIsMissing_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPost("""
                {"title":"Интерстеллар"}
                """, "application/json"));
    }

    @Test
    void postMovies_whenYearIsString_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPost("""
                {"title":"Интерстеллар","year":"2014"}
                """, "application/json"));
    }

    @Test
    void postMovies_whenYearIsFractional_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPost("""
                {"title":"Интерстеллар","year":2014.5}
                """, "application/json"));
    }

    @Test
    void postMovies_whenYearIsNull_returnsUnprocessableEntity() throws Exception {
        assertValidationError(sendPost("""
                {"title":"Интерстеллар","year":null}
                """, "application/json"));
    }

    @Test
    void postMovies_whenMultipleFieldsAreInvalid_returnsAllErrors() throws Exception {
        HttpResponse<String> response = sendPost("""
                {"title":"","year":"2014"}
                """, "application/json");

        JsonArray details = assertValidationError(response);

        assertEquals(2, details.size());

        assertTrue(details.contains(new JsonPrimitive("Название не должно быть пустым")));

        assertTrue(details.contains(new JsonPrimitive("Год выпуска должен быть числом")));
    }

    private JsonArray assertValidationError(HttpResponse<String> response) {
        JsonObject error = assertErrorResponse(response, 422, "Ошибка валидации");

        JsonArray details = error.getAsJsonArray("details");

        assertNotNull(details);
        assertTrue(details.size() > 0);

        for (JsonElement detail : details) {
            assertTrue(detail.isJsonPrimitive() && detail.getAsJsonPrimitive().isString());

            assertTrue(!detail.getAsString().isBlank());
        }

        assertStoreEmpty();

        return details;
    }
}