package ru.practicum.moviehub.http;

import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.model.Movie;
import ru.practicum.moviehub.store.MoviesStore;
import ru.practicum.moviehub.api.ApiErrorType;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.util.Optional;

/**
 * Обрабатывает HTTP-запросы к коллекции фильмов.
 */
public class MoviesHandler extends BaseHttpHandler {

    private final MoviesStore store;

    public MoviesHandler(MoviesStore store) {
        this.store = store;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        if (path.equals("/movies")) {
            handleCollection(exchange);
            return;
        }

        if (path.matches("/movies/[^/]+")) {
            String rawId = path.substring("/movies/".length());
            handleMovieById(exchange, rawId);
            return;
        }

        sendError(exchange, ApiErrorType.MOVIE_NOT_FOUND);
    }

    private void handleCollection(HttpExchange exchange) throws IOException {
        switch (exchange.getRequestMethod()) {
            case "GET" -> handleGetMovies(exchange);
            case "POST" -> handlePost(exchange);
            default -> sendMethodNotAllowed(exchange, "GET, POST");
        }
    }

    private void handleGetMovies(HttpExchange exchange) throws IOException {
        Optional<Integer> year;

        try {
            year = readYearParameter(exchange);
        } catch (IllegalArgumentException e) {
            sendError(exchange, ApiErrorType.INVALID_YEAR_PARAMETER);
            return;
        }

        List<Movie> movies = year.map(store::getByYear).orElseGet(store::getAll);

        sendJson(exchange, 200, gson.toJson(movies));
    }

    private void handleMovieById(HttpExchange exchange, String rawId) throws IOException {
        String method = exchange.getRequestMethod();

        if (!method.equals("GET") && !method.equals("DELETE")) {
            sendMethodNotAllowed(exchange, "GET, DELETE");
            return;
        }

        int id;

        try {
            id = Integer.parseInt(rawId);
        } catch (NumberFormatException e) {
            sendError(exchange, ApiErrorType.INVALID_ID);
            return;
        }

        switch (method) {
            case "GET" -> handleGetById(exchange, id);
            case "DELETE" -> handleDeleteById(exchange, id);
        }
    }


    private void handleGetById(HttpExchange exchange, int id) throws IOException {
        Optional<Movie> movie = store.getById(id);

        if (movie.isEmpty()) {
            sendError(exchange, ApiErrorType.MOVIE_NOT_FOUND);
            return;
        }

        sendJson(exchange, 200, gson.toJson(movie.get()));
    }

    private void handleDeleteById(HttpExchange exchange, int id) throws IOException {
        if (!store.deleteById(id)) {
            sendError(exchange, ApiErrorType.MOVIE_NOT_FOUND);
            return;
        }

        sendNoContent(exchange);
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        if (!isJsonRequest(exchange)) {
            sendError(exchange, ApiErrorType.UNSUPPORTED_MEDIA_TYPE);
            return;
        }

        JsonObject request;

        try {
            request = readJsonObject(exchange);
        } catch (JsonSyntaxException e) {
            sendError(exchange, ApiErrorType.INVALID_JSON);
            return;
        }

        List<String> errors = validateMovie(request);

        if (!errors.isEmpty()) {
            sendError(exchange, ApiErrorType.VALIDATION_ERROR, errors);
            return;
        }

        String title = request.get("title").getAsString();
        int year = request.get("year").getAsInt();

        Movie movie = store.add(title, year);

        sendJson(exchange, 201, gson.toJson(movie));
    }


    private void validateTitle(JsonElement title, List<String> errors) {
        if (title == null || !title.isJsonPrimitive() || !title.getAsJsonPrimitive().isString()) {
            errors.add("Название должно быть строкой");
            return;
        }

        String value = title.getAsString();

        if (value.isBlank()) {
            errors.add("Название не должно быть пустым");
        } else if (value.length() > 100) {
            errors.add("Название не должно превышать 100 символов");
        }
    }

    private void validateYear(JsonElement value, List<String> errors) {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            errors.add("Год выпуска должен быть числом");
            return;
        }

        int year;

        try {
            year = value.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            errors.add("Год выпуска должен быть целым числом");
            return;
        }

        int maxYear = Year.now().getValue() + 1;

        if (year < 1888 || year > maxYear) {
            errors.add("Год выпуска должен быть между 1888 и " + maxYear);
        }
    }

    private List<String> validateMovie(JsonObject request) {
        List<String> errors = new ArrayList<>();

        validateTitle(request.get("title"), errors);
        validateYear(request.get("year"), errors);

        return errors;
    }

    private Optional<Integer> readYearParameter(HttpExchange exchange) {
        return readQueryParameter(exchange, "year").map(Integer::parseInt);
    }
}