package ru.practicum.moviehub.api;

/**
 * Определяет типы ошибок API, соответствующие им
 * HTTP-статусы и стандартные сообщения.
 */
public enum ApiErrorType {

    INVALID_JSON(400, "Некорректный JSON"),
    INVALID_ID(400, "Некорректный ID"),
    INVALID_YEAR_PARAMETER(400, "Некорректный параметр year"),
    MOVIE_NOT_FOUND(404, "Фильм не найден"),
    METHOD_NOT_ALLOWED(405, "Метод не поддерживается"),
    UNSUPPORTED_MEDIA_TYPE(415, "Неподдерживаемый тип содержимого"),
    VALIDATION_ERROR(422, "Ошибка валидации");

    private final int status;
    private final String message;

    ApiErrorType(int status, String message) {
        this.status = status;
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}