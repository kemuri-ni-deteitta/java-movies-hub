package ru.practicum.moviehub.store;

import ru.practicum.moviehub.model.Movie;

import java.util.HashMap;
import java.util.Map;

/**
 * Хранит фильмы в оперативной памяти и присваивает
 * им идентификаторы при добавлении.
 */
public class MoviesStore {

    private final Map<Integer, Movie> movies = new HashMap<>();
    private int nextId = 1;

    /**
     * Добавляет фильм в хранилище с новым идентификатором.
     *
     * @return сохранённый фильм с присвоенным ID
     */
    public Movie add(String title, int year) {
        Movie movie = new Movie(nextId++, title, year);
        movies.put(movie.getId(), movie);

        return movie;
    }

    /**
     * Очищает хранилище и сбрасывает счётчик идентификаторов.
     */
    public void clear() {
        movies.clear();
        nextId = 1;
    }

}