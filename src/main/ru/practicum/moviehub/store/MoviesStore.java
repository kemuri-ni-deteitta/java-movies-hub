package ru.practicum.moviehub.store;

import ru.practicum.moviehub.model.Movie;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;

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
     * Возвращает неизменяемый снимок текущей коллекции фильмов.
     *
     * @return список сохранённых фильмов без гарантии порядка
     */
    public List<Movie> getAll() {
        return List.copyOf(movies.values());
    }

    /**
     * Возвращает фильм по его идентификатору.
     *
     * @param id идентификатор фильма
     * @return фильм или пустой Optional, если фильм не найден
     */
    public Optional<Movie> getById(int id) {
        return Optional.ofNullable(movies.get(id));
    }

    /**
     * Удаляет фильм по его идентификатору.
     *
     * @param id идентификатор фильма
     * @return {@code true}, если фильм был удалён, иначе {@code false}
     */
    public boolean deleteById(int id) {
        return movies.remove(id) != null;
    }

    /**
     * Возвращает список фильмов за указанный год выпуска.
     *
     * @param year год выпуска фильма
     * @return неизменяемый список фильмов, соответствующих указанному году
     */
    public List<Movie> getByYear(int year) {
        return movies.values().stream().filter(movie -> movie.getYear() == year).toList();
    }

    /**
     * Очищает хранилище и сбрасывает счётчик идентификаторов.
     */
    public void clear() {
        movies.clear();
        nextId = 1;
    }

}