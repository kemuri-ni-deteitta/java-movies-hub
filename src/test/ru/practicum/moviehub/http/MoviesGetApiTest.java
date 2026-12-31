package ru.practicum.moviehub.http;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Интеграционные тесты получения фильмов через HTTP API.
 */
public class MoviesGetApiTest extends BaseMoviesApiTest {

    @Test
    void getMovies_whenEmpty_returnsEmptyArray() throws Exception {
        HttpResponse<String> response = sendGetMovies();

        JsonArray movies = assertJsonResponse(response, 200).getAsJsonArray();

        assertEquals(0, movies.size(), "При пустом хранилище ожидается пустой JSON-массив");
    }

    @Test
    void getMovies_whenNotEmpty_returnsMovies() throws Exception {
        JsonObject firstMovie = postMovie("Интерстеллар", 2014);
        JsonObject secondMovie = postMovie("Начало", 2010);

        HttpResponse<String> response = sendGetMovies();

        JsonArray movies = assertJsonResponse(response, 200).getAsJsonArray();
        assertEquals(2, movies.size());
        assertTrue(movies.contains(firstMovie));
        assertTrue(movies.contains(secondMovie));
    }

    @Test
    void getMovie_whenIdExists_returnsMovie() throws Exception {
        JsonObject createdMovie = postMovie("Интерстеллар", 2014);

        int id = createdMovie.get("id").getAsInt();

        HttpResponse<String> response = sendGet("/movies/" + id);

        JsonObject movie = assertJsonResponse(response, 200).getAsJsonObject();

        assertEquals(createdMovie, movie);
    }

    @Test
    void getMovie_whenIdNotFound_returnsNotFound() throws Exception {
        HttpResponse<String> response = sendGet("/movies/999");

        assertErrorResponse(response, 404, "Фильм не найден");
    }

    @Test
    void getMovie_whenIdIsInvalid_returnsBadRequest() throws Exception {
        HttpResponse<String> response = sendGet("/movies/abc");

        assertErrorResponse(response, 400, "Некорректный ID");
    }

    @Test
    void getMovies_whenYearSpecified_returnsFilteredMovies() throws Exception {
        JsonObject firstMovie = postMovie("Интерстеллар", 2014);
        JsonObject secondMovie = postMovie("Одержимость", 2014);
        postMovie("Начало", 2010);

        HttpResponse<String> response = sendGet("/movies?year=2014");

        JsonArray movies = assertJsonResponse(response, 200).getAsJsonArray();
        assertEquals(2, movies.size());
        assertTrue(movies.contains(firstMovie));
        assertTrue(movies.contains(secondMovie));
    }

    @Test
    void getMovies_whenYearHasNoMatches_returnsEmptyArray() throws Exception {
        postMovie("Интерстеллар", 2014);

        HttpResponse<String> response = sendGet("/movies?year=2010");

        JsonArray movies = assertJsonResponse(response, 200).getAsJsonArray();
        assertEquals(0, movies.size());
    }

    @Test
    void getMovies_whenYearIsInvalid_returnsBadRequest() throws Exception {
        HttpResponse<String> response = sendGet("/movies?year=abc");

        assertErrorResponse(response, 400, "Некорректный параметр year");
    }

    @Test
    void getMovies_whenYearIsEmpty_returnsBadRequest() throws Exception {
        assertErrorResponse(sendGet("/movies?year="), 400, "Некорректный параметр year");
    }

    @Test
    void getMovies_whenYearHasNoValue_returnsBadRequest() throws Exception {
        assertErrorResponse(sendGet("/movies?year"), 400, "Некорректный параметр year");
    }

    @Test
    void getMovies_whenYearIsRepeated_returnsBadRequest() throws Exception {
        assertErrorResponse(sendGet("/movies?year=2014&year=2010"), 400, "Некорректный параметр year");
    }

    @Test
    void getMovies_whenYearIsFractional_returnsBadRequest() throws Exception {
        assertErrorResponse(sendGet("/movies?year=2014.5"), 400, "Некорректный параметр year");
    }

    @Test
    void getMovies_whenYearExceedsIntegerRange_returnsBadRequest() throws Exception {
        assertErrorResponse(sendGet("/movies?year=2147483648"), 400, "Некорректный параметр year");
    }

    @Test
    void getMovies_whenQueryParameterIsUnknown_returnsAllMovies() throws Exception {
        JsonObject movie = postMovie("Интерстеллар", 2014);

        HttpResponse<String> response = sendGet("/movies?limit=10");

        JsonArray movies = assertJsonResponse(response, 200).getAsJsonArray();
        assertEquals(1, movies.size());
        assertTrue(movies.contains(movie));
    }

    @Test
    void getMovies_whenQueryContainsEncodedSeparators_returnsFilteredMovies() throws Exception {
        JsonObject movie = postMovie("Интерстеллар", 2014);
        postMovie("Начало", 2010);

        HttpResponse<String> response = sendGet("/movies?note=hello%26year%3D2010&year=2014");

        JsonArray movies = assertJsonResponse(response, 200).getAsJsonArray();
        assertEquals(1, movies.size());
        assertTrue(movies.contains(movie));
    }

}