package ru.practicum.moviehub.http;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Интеграционные тесты операции удаления фильмов через HTTP API.
 */
public class MoviesDeleteApiTest extends BaseMoviesApiTest {

    @Test
    void deleteMovie_whenIdExists_returnsNoContent() throws Exception {
        JsonObject movie = postMovie("Интерстеллар", 2014);
        int id = movie.get("id").getAsInt();

        HttpResponse<String> response = sendDelete("/movies/" + id);

        assertEquals(204, response.statusCode());
        assertJsonContentType(response);
        assertTrue(response.body().isEmpty());

        assertErrorResponse(sendGet("/movies/" + id), 404, "Фильм не найден");
    }

    @Test
    void deleteMovie_whenIdNotFound_returnsNotFound() throws Exception {
        HttpResponse<String> response = sendDelete("/movies/999");

        assertErrorResponse(response, 404, "Фильм не найден");
    }

    @Test
    void deleteMovie_whenIdIsInvalid_returnsBadRequest() throws Exception {
        HttpResponse<String> response = sendDelete("/movies/abc");

        assertErrorResponse(response, 400, "Некорректный ID");
    }

}