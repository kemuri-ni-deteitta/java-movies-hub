package ru.practicum.moviehub.http;

import com.sun.net.httpserver.HttpServer;
import ru.practicum.moviehub.store.MoviesStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;

/**
 * Управляет жизненным циклом HTTP-сервера приложения Movie Hub.
 */
public class MoviesServer {

    private final HttpServer server;

    /**
     * Создаёт HTTP-сервер, привязанный к localhost
     * на указанном порту.
     *
     * @param store хранилище фильмов
     * @param port  порт HTTP-сервера
     * @throws UncheckedIOException если не удалось создать сервер
     */
    public MoviesServer(MoviesStore store, int port) {
        try {
            server = HttpServer.create(
                    new InetSocketAddress("localhost", port),
                    0
            );
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Не удалось создать HTTP-сервер", e
            );
        }

        server.createContext("/movies", new MoviesHandler(store));
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }
}