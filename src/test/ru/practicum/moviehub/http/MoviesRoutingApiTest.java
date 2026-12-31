package ru.practicum.moviehub.http;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Интеграционные тесты маршрутизации HTTP-запросов.
 */
public class MoviesRoutingApiTest extends BaseMoviesApiTest {

    @Test
    void movies_whenMethodIsNotAllowed_returnsMethodNotAllowed() throws Exception {
        HttpResponse<String> response = sendRequestWithoutBody("PUT", "/movies");

        assertErrorResponse(response, 405, "Метод не поддерживается");
        assertEquals("GET, POST", response.headers().firstValue("Allow").orElse(""));
    }

    @Test
    void movie_whenMethodIsNotAllowed_returnsMethodNotAllowed() throws Exception {
        JsonObject movie = postMovie("Интерстеллар", 2014);
        int id = movie.get("id").getAsInt();

        HttpResponse<String> response = sendRequestWithoutBody("PUT", "/movies/" + id);

        assertErrorResponse(response, 405, "Метод не поддерживается");
        assertEquals("GET, DELETE", response.headers().firstValue("Allow").orElse(""));
    }

    @Test
    void getMovies_whenPathHasTrailingSlash_returnsNotFound() throws Exception {
        assertErrorResponse(sendGet("/movies/"), 404, "Фильм не найден");
    }

    @Test
    void getMovies_whenPathHasInvalidPrefix_returnsNotFound() throws Exception {
        assertErrorResponse(sendGet("/movies-extra"), 404, "Фильм не найден");
    }

    @Test
    void getMovie_whenPathHasExtraSegment_returnsNotFound() throws Exception {
        JsonObject movie = postMovie("Интерстеллар", 2014);
        int id = movie.get("id").getAsInt();

        HttpResponse<String> response = sendGet("/movies/" + id + "/extra");

        assertErrorResponse(response, 404, "Фильм не найден");
    }

    @Test
    void deleteMovie_whenPathHasExtraSegment_preservesMovie() throws Exception {
        JsonObject movie = postMovie("Интерстеллар", 2014);
        int id = movie.get("id").getAsInt();

        HttpResponse<String> response = sendDelete("/movies/" + id + "/extra");

        assertErrorResponse(response, 404, "Фильм не найден");
        HttpResponse<String> getResponse = sendGet("/movies/" + id);

        assertEquals(200, getResponse.statusCode());
    }

    @Test
    void getMovie_whenIdExceedsIntegerRange_returnsBadRequest() throws Exception {
        assertErrorResponse(sendGet("/movies/2147483648"), 400, "Некорректный ID");
    }

}