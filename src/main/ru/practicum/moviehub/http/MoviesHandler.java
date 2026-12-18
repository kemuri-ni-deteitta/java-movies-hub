package ru.practicum.moviehub.http;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.model.Movie;
import ru.practicum.moviehub.store.MoviesStore;
import ru.practicum.moviehub.api.ErrorResponse;

import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Обрабатывает HTTP-запросы к коллекции фильмов.
 */
public class MoviesHandler extends BaseHttpHandler {

    private final MoviesStore store;
    private final Gson gson = new Gson();

    public MoviesHandler(MoviesStore store) {
        this.store = store;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        switch (exchange.getRequestMethod()) {
            case "GET" -> sendJson(exchange, 200, gson.toJson(store.getAll()));
            case "POST" -> handlePost(exchange);
            default -> {
                exchange.getResponseHeaders().set("Allow", "GET, POST");
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        String requestBody;

        try (InputStream inputStream = exchange.getRequestBody()) {
            requestBody = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }

        JsonObject request = gson.fromJson(requestBody, JsonObject.class);

        String title = request.get("title").getAsString();
        int year = request.get("year").getAsInt();

        List<String> errors = new ArrayList<>();

        if (title.isBlank()) {
            errors.add("Название не должно быть пустым");
        }

        if (!errors.isEmpty()) {
            ErrorResponse error = new ErrorResponse("Ошибка валидации", errors);

            sendJson(exchange, 422, gson.toJson(error));
            return;
        }


        Movie movie = store.add(title, year);

        sendJson(exchange, 201, gson.toJson(movie));
    }
}