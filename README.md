<h1 align="center">🎬 Movie Hub</h1>

<p align="center">
  <strong>REST API для управления персональной коллекцией фильмов</strong>
</p>

<p align="center">
  Учебный Java-проект, реализованный с использованием Core Java, Gson и TDD.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Gson-2.10.1-4285F4?style=for-the-badge" alt="Gson 2.10.1" />
  <img src="https://img.shields.io/badge/JUnit_Jupiter-5.4.2-25A162?style=for-the-badge&logo=junit5&logoColor=white" alt="JUnit Jupiter 5.4.2" />
  <img src="https://img.shields.io/badge/REST_API-HTTP-64748B?style=for-the-badge" alt="REST API на HTTP" />
</p>

<p align="center">
  <a href="#about">О проекте</a> ·
  <a href="#api">REST API</a> ·
  <a href="#architecture">Архитектура</a> ·
  <a href="#getting-started">Запуск</a> ·
  <a href="#testing">Тестирование</a>
</p>

---

## Содержание

- [О проекте](#about)
- [Постановка задачи](#requirements)
- [Функциональность](#features)
- [REST API](#api)
- [Технологический стек](#stack)
- [Архитектура](#architecture)
- [Структура проекта](#structure)
- [Компоненты приложения](#components)
- [Диаграмма классов](#diagrams)
- [Запуск приложения](#getting-started)
- [Тестирование](#testing)
- [Полученные навыки](#skills)
- [Ограничения](#limitations)

<a name="about"></a>

## 📖 О проекте

**Movie Hub** — учебный HTTP-сервис для управления коллекцией фильмов. Приложение позволяет добавлять фильмы, получать список сохранённых записей, искать фильмы по идентификатору, фильтровать их по году выпуска и удалять.

Проект предназначен для изучения принципов разработки REST API на Java без стороннего веб-фреймворка. Сервер построен на стандартном JDK HttpServer, обмен данными выполняется в формате JSON, а коллекция хранится в оперативной памяти.

Разработка велась по методологии **TDD (Test-Driven Development)**: от определения контрактов HTTP API и написания интеграционных тестов до реализации обработчиков, валидации и последовательного рефакторинга.

<a name="requirements"></a>

## 🎯 Постановка задачи

Требования к сервису:

- Запуск HTTP-сервера на `localhost:8080`.
- Обмен данными в формате JSON с кодировкой UTF-8.
- Хранение фильмов в оперативной памяти с автоматическим присвоением уникальных идентификаторов.
- Реализация получения, создания, удаления и фильтрации фильмов через HTTP API.
- Валидация входящих данных и формирование ошибок с соответствующими HTTP-статусами.
- Разделение модели данных, хранилища и HTTP-обработчиков.
- Проверка успешных, негативных и граничных сценариев интеграционными тестами.

<a name="features"></a>

## ✨ Функциональность

| Возможность | Описание |
|---|---|
| Получение коллекции | Возвращает все сохранённые фильмы или пустой массив. |
| Создание фильма | Проверяет входные данные, присваивает идентификатор и сохраняет запись. |
| Поиск по ID | Возвращает конкретный фильм либо сообщение об ошибке. |
| Удаление | Удаляет запись по идентификатору и возвращает ответ без тела. |
| Фильтрация | Возвращает фильмы за указанный год выпуска. |
| Обработка ошибок | Формирует единообразные JSON-ответы с описанием ошибки и, при необходимости, деталями валидации. |

### Правила валидации

| Поле | Требование |
|---|---|
| `title` | Обязательная строка длиной от 1 до 100 символов, не состоящая только из пробельных символов. |
| `year` | Обязательное целое числовое значение от 1888 до текущего года + 1 включительно. |
| `id` | Присваивается сервером; в пути запроса ожидается значение, преобразуемое в Java `int`. |

При создании фильма строковые представления числа, например `"2014"`, и дробные значения года отклоняются. Допустимый верхний год вычисляется динамически с помощью Java Time API.

<a name="api"></a>

## 🌐 REST API

Базовый адрес: `http://localhost:8080`

### Эндпоинты

| Метод | Путь | Назначение | Успешный ответ | Возможные ошибки |
|---|---|---|---|---|
| `GET` | `/movies` | Получить коллекцию | `200 OK` | — |
| `POST` | `/movies` | Создать фильм | `201 Created` | `400`, `415`, `422` |
| `GET` | `/movies/{id}` | Получить фильм по ID | `200 OK` | `400`, `404` |
| `DELETE` | `/movies/{id}` | Удалить фильм | `204 No Content` | `400`, `404` |
| `GET` | `/movies?year=2014` | Отфильтровать коллекцию | `200 OK` | `400` |

Для создания фильма в запросе необходимо указать `Content-Type: application/json`. Ответы сервиса содержат заголовок `Content-Type: application/json; charset=UTF-8`, включая `204 No Content`, тело которого остаётся пустым.

Неподдерживаемые методы на известных маршрутах возвращают `405 Method Not Allowed` и заголовок `Allow`.

### Пример использования

Ниже приведён воспроизводимый сценарий для только что запущенного сервера с пустым хранилищем. Значения ID в примерах соответствуют этому состоянию; при работе с уже заполненной коллекцией следует использовать идентификатор из ответа на POST.

**1. Создать фильм**

```bash
curl -i -X POST http://localhost:8080/movies \
  -H 'Content-Type: application/json' \
  -d '{"title":"Интерстеллар","year":2014}'
```

Ожидаемый статус: `201 Created`.

```json
{
  "id": 1,
  "title": "Интерстеллар",
  "year": 2014
}
```

**2. Получить коллекцию**

```bash
curl -i http://localhost:8080/movies
```

Ожидаемый статус: `200 OK`.

```json
[
  {
    "id": 1,
    "title": "Интерстеллар",
    "year": 2014
  }
]
```

**3. Получить фильм по ID и отфильтровать коллекцию**

```bash
curl -i http://localhost:8080/movies/1
curl -i 'http://localhost:8080/movies?year=2014'
```

Первый запрос возвращает объект фильма, второй — JSON-массив подходящих фильмов. Если фильмов за запрошенный год нет, сервер возвращает `200 OK` и пустой массив `[]`.

**4. Удалить фильм**

```bash
curl -i -X DELETE http://localhost:8080/movies/1
```

Ожидаемый результат: `204 No Content`. Повторный запрос `GET /movies/1` вернёт `404 Not Found`.

### Контракт ошибок

| Статус | Условие | Значение поля `error` |
|---|---|---|
| `400 Bad Request` | Некорректный JSON или тело не является JSON-объектом | Некорректный JSON |
| `400 Bad Request` | Некорректный ID | Некорректный ID |
| `400 Bad Request` | Некорректный параметр года | Некорректный параметр year |
| `404 Not Found` | Фильм не найден | Фильм не найден |
| `405 Method Not Allowed` | HTTP-метод не поддерживается для ресурса | Метод не поддерживается |
| `415 Unsupported Media Type` | Тип содержимого запроса не поддерживается | Неподдерживаемый тип содержимого |
| `422 Unprocessable Entity` | Нарушены правила валидации полей | Ошибка валидации |

Пример запроса с некорректными данными:

```bash
curl -i -X POST http://localhost:8080/movies \
  -H 'Content-Type: application/json' \
  -d '{"title":"","year":"2014"}'
```

Ожидаемый ответ — `422 Unprocessable Entity`:

```json
{
  "error": "Ошибка валидации",
  "details": [
    "Название не должно быть пустым",
    "Год выпуска должен быть числом"
  ]
}
```

<details>
<summary><strong>Дополнительные правила маршрутизации и фильтрации</strong></summary>

- `/movies` поддерживает GET и POST, а `/movies/{id}` — GET и DELETE.
- Маршрутизация строгая: завершающий слеш и дополнительные сегменты пути не поддерживаются. Для неизвестных путей, попадающих в контекст обработчика фильмов, возвращается `404`.
- Query-параметр `year` необязателен. При его отсутствии запрос возвращает всю коллекцию.
- Пустое, повторяющееся или непреобразуемое в `int` значение `year` приводит к `400`. Неизвестные query-параметры игнорируются.
- Ограничения диапазона года используются при создании фильма. При фильтрации обрабатывается любое целое значение типа `int`; отсутствие совпадений означает пустой массив.

</details>

<a name="stack"></a>

## 🛠️ Технологический стек

| Технология | Категория | Применение |
|---|---|---|
| Java 21 | Язык и JDK | Основная реализация приложения и тестов. |
| JDK HttpServer | Стандартный API | Создание HTTP-сервера, регистрация контекста и обработка запросов. |
| Java HttpClient | Стандартный API | Отправка реальных HTTP-запросов в интеграционных тестах. |
| Gson 2.10.1 | Библиотека | Сериализация, чтение JSON и формирование ответов. |
| JUnit Jupiter 5.4.2 | Тестовый фреймворк | Локальные интеграционные тесты, управление их жизненным циклом и проверки. |
| Collections, Stream API, Optional | Стандартная библиотека | Хранение, фильтрация и поиск фильмов. |
| Java Time API | Стандартная библиотека | Динамическая верхняя граница года выпуска. |
| IntelliJ IDEA | IDE | Настройка JDK, исходных каталогов, библиотек и запуск. |
| Git | Система контроля версий | Пошаговая разработка, рефакторинг и фиксация изменений. |

Приложение не требует Spring, базы данных, Maven или Gradle. Локальные JAR-зависимости находятся в каталоге `lib/` и подключены через конфигурацию проекта IntelliJ IDEA.

<a name="architecture"></a>

## 🏗️ Архитектура

Приложение разделено на модель данных, хранилище, HTTP-слой и компоненты представления ошибок. Отдельная точка входа собирает зависимости, создаёт сервер и управляет запуском приложения.

```mermaid
flowchart TD
    Client["HTTP-клиент"] -->|"HTTP-запрос"| Server["MoviesServer / JDK HttpServer"]
    Server -->|"Контекст /movies"| Handler["MoviesHandler"]
    Handler --> Route["Маршрутизация и валидация"]
    Route -->|"Корректный запрос"| Store["MoviesStore"]
    Store --> Model["Movie"]
    Store -->|"Результат операции"| Handler
    Route -->|"Ошибка"| Error["ApiErrorType / ErrorResponse"]
    Handler -->|"Результат операции"| Base["BaseHttpHandler"]
    Error --> Base
    Base -->|"HTTP-статус и JSON / пустое тело"| Client
```

### Архитектурные решения

| Принцип / подход | Применение в проекте |
|---|---|
| Separation of Concerns | Модель, хранение данных, маршрутизация, обработка HTTP и представление ошибок разделены между компонентами. |
| Single Responsibility | `MoviesStore` работает с коллекцией без зависимости от HTTP; `MoviesServer` управляет жизненным циклом сервера. |
| Dependency Injection | Хранилище создаётся в точке входа и передаётся через конструкторы сервера и обработчика. |
| DRY | Общие методы обработки HTTP и JSON вынесены в `BaseHttpHandler`, а повторяющаяся тестовая инфраструктура — в базовый тестовый класс. |
| Immutability | `Movie` не изменяется после создания; методы выборки возвращают неизменяемые списки. |
| Guard Clauses | Некорректные запросы завершаются ранним возвратом после формирования ошибки. |
| TDD | Контракты API закрепляются тестами, функциональность реализуется поэтапно и дорабатывается с сохранением проверенного поведения. |

Общий HTTP-слой не зависит от коллекции фильмов. При добавлении обработчика другого ресурса можно переиспользовать механизмы чтения JSON и query-параметров, отправки ответов и ошибок. Для расширения операций с фильмами достаточно дополнить маршрутизацию и соответствующую логику работы с хранилищем.

<details>
<summary><strong>Последовательность обработки POST /movies</strong></summary>

```mermaid
sequenceDiagram
    participant C as HTTP-клиент
    participant S as HTTP-сервер
    participant H as MoviesHandler
    participant M as MoviesStore

    C->>S: POST /movies + JSON
    S->>H: HttpExchange
    H->>H: Проверка Content-Type
    alt Тип содержимого не поддерживается
        H-->>C: 415 + JSON ошибки
    else application/json
        H->>H: Чтение и разбор JSON
        alt Некорректный JSON
            H-->>C: 400 + JSON ошибки
        else Корректный JSON-объект
            H->>H: Валидация title и year
            alt Ошибки валидации
                H-->>C: 422 + error и details
            else Данные корректны
                H->>M: add(title, year)
                M-->>H: Movie с новым ID
                H-->>C: 201 + JSON фильма
            end
        end
    end
```

</details>

<a name="structure"></a>

## 📂 Структура проекта

```text
java-movies-hub/
├── lib/                              # Локальные JAR-зависимости
├── src/
│   ├── main/
│   │   └── ru/practicum/moviehub/
│   │       ├── MovieHubApp.java       # Точка входа
│   │       ├── api/
│   │       │   ├── ApiErrorType.java
│   │       │   └── ErrorResponse.java
│   │       ├── http/
│   │       │   ├── BaseHttpHandler.java
│   │       │   ├── MoviesHandler.java
│   │       │   └── MoviesServer.java
│   │       ├── model/
│   │       │   └── Movie.java
│   │       └── store/
│   │           └── MoviesStore.java
│   └── test/
│       └── ru/practicum/moviehub/http/  # Интеграционные тесты API
└── README.md
```

<a name="components"></a>

## 🧩 Компоненты приложения

### Точка входа

| Компонент | Тип | Назначение |
|---|---|---|
| [`MovieHubApp`](src/main/ru/practicum/moviehub/MovieHubApp.java) | Class | Создаёт хранилище и HTTP-сервер, запускает приложение и регистрирует shutdown hook для остановки сервера. |

### Model и Store

| Компонент | Тип | Назначение |
|---|---|---|
| [`Movie`](src/main/ru/practicum/moviehub/model/Movie.java) | Final class | Неизменяемая модель фильма с идентификатором, названием и годом выпуска. |
| [`MoviesStore`](src/main/ru/practicum/moviehub/store/MoviesStore.java) | Class | Хранит фильмы в `HashMap`, присваивает ID, выполняет добавление, выборку, поиск, фильтрацию и удаление. |

### HTTP

| Компонент | Тип | Назначение |
|---|---|---|
| [`MoviesServer`](src/main/ru/practicum/moviehub/http/MoviesServer.java) | Class | Создаёт JDK HttpServer на указанном порту, регистрирует контекст `/movies` и управляет запуском и остановкой. |
| [`BaseHttpHandler`](src/main/ru/practicum/moviehub/http/BaseHttpHandler.java) | Abstract class | Реализует общую работу с HTTP: чтение JSON и query-параметров, проверку типа содержимого, отправку JSON, пустых ответов и ошибок. |
| [`MoviesHandler`](src/main/ru/practicum/moviehub/http/MoviesHandler.java) | Class | Маршрутизирует запросы, проверяет идентификаторы и входные данные, вызывает операции хранилища и формирует ответы. |

### API errors

| Компонент | Тип | Назначение |
|---|---|---|
| [`ApiErrorType`](src/main/ru/practicum/moviehub/api/ApiErrorType.java) | Enum | Сопоставляет типы ошибок с HTTP-статусами и стандартными сообщениями. |
| [`ErrorResponse`](src/main/ru/practicum/moviehub/api/ErrorResponse.java) | Final class | Представляет тело JSON-ошибки с полем `error` и необязательным списком `details`. |

<a name="diagrams"></a>

## 📐 Диаграмма классов

<details>
<summary><strong>UML — модель, HTTP-обработчики и зависимости</strong></summary>

```mermaid
classDiagram
    class HttpHandler {
        <<interface>>
        +handle(HttpExchange exchange) void
    }

    class MovieHubApp {
        +main(String[] args) void$
    }

    class MoviesServer {
        -HttpServer server
        +MoviesServer(MoviesStore store, int port)
        +start() void
        +stop() void
    }

    class BaseHttpHandler {
        <<abstract>>
        #Gson gson
        #sendJson(HttpExchange exchange, int status, String json) void
        #sendNoContent(HttpExchange exchange) void
        #sendError(HttpExchange exchange, ApiErrorType type) void
        #sendMethodNotAllowed(HttpExchange exchange, String allowedMethods) void
        #readQueryParameter(HttpExchange exchange, String parameterName) Optional~String~
        #isJsonRequest(HttpExchange exchange) boolean
        #readJsonObject(HttpExchange exchange) JsonObject
    }

    class MoviesHandler {
        -MoviesStore store
        +MoviesHandler(MoviesStore store)
        +handle(HttpExchange exchange) void
        -handleCollection(HttpExchange exchange) void
        -handleMovieById(HttpExchange exchange, String rawId) void
        -handleGetMovies(HttpExchange exchange) void
        -handleGetById(HttpExchange exchange, int id) void
        -handlePost(HttpExchange exchange) void
        -handleDeleteById(HttpExchange exchange, int id) void
        -validateMovie(JsonObject request) List~String~
    }

    class MoviesStore {
        -Map movies
        -int nextId
        +add(String title, int year) Movie
        +getAll() List~Movie~
        +getById(int id) Optional~Movie~
        +getByYear(int year) List~Movie~
        +deleteById(int id) boolean
        +clear() void
    }

    class Movie {
        -int id
        -String title
        -int year
        +getId() int
        +getTitle() String
        +getYear() int
    }

    class ApiErrorType {
        <<enumeration>>
        -int status
        -String message
        +getStatus() int
        +getMessage() String
    }

    class ErrorResponse {
        -String error
        -List~String~ details
        +ErrorResponse(String error, List~String~ details)
    }

    MovieHubApp ..> MoviesServer : creates
    MovieHubApp ..> MoviesStore : creates
    MoviesServer ..> MoviesHandler : registers
    BaseHttpHandler ..|> HttpHandler : implements
    BaseHttpHandler <|-- MoviesHandler
    MoviesHandler --> MoviesStore : uses
    MoviesStore --> Movie : stores
    BaseHttpHandler ..> ApiErrorType : uses
    BaseHttpHandler ..> ErrorResponse : creates
```

</details>

<a name="getting-started"></a>

## 🚀 Запуск приложения

### Требования

- JDK 21.
- Git для клонирования репозитория.
- IntelliJ IDEA для запуска с готовой конфигурацией проекта либо терминал с доступными `javac` и `java`.
- Свободный порт 8080.
- `curl` — необязательный инструмент для ручной проверки HTTP API.

### Клонирование

```bash
git clone --branch develop https://github.com/kemuri-ni-deteitta/java-movies-hub.git
cd java-movies-hub
```

### Запуск в IntelliJ IDEA

1. Открыть корень клонированного проекта в IntelliJ IDEA.
2. Убедиться, что Project SDK и Language Level соответствуют Java 21.
3. Проверить, что `src/main` отмечен как Sources Root, а `src/test` — как Test Sources Root.
4. Убедиться, что библиотеки из `lib/` подключены к модулю проекта. Их настройки уже описаны в конфигурации IDE.
5. Запустить метод `main()` класса [`MovieHubApp`](src/main/ru/practicum/moviehub/MovieHubApp.java).

Сервер будет доступен по адресу `http://localhost:8080`. Для завершения работы достаточно остановить процесс приложения.

<details>
<summary><strong>Запуск из терминала (Linux / macOS)</strong></summary>

Из корня репозитория:

```bash
mkdir -p out
find src/main -name '*.java' -print0 | \
  xargs -0 javac -encoding UTF-8 -cp 'lib/*' -d out
java -cp 'out:lib/*' ru.practicum.moviehub.MovieHubApp
```

В Windows в строке classpath вместо `:` используется разделитель `;`. Для компиляции можно воспользоваться IntelliJ IDEA.

</details>

<a name="testing"></a>

## 🧪 Тестирование

Тесты взаимодействуют с запущенным HTTP-сервером через Java HttpClient и проверяют реальные ответы API: статусы, заголовки, JSON-структуру, изменение состояния хранилища и сообщения об ошибках.

Реализовано **43 интеграционных теста**:

| Зона проверки | Количество |
|---|---:|
| Получение и фильтрация фильмов | 15 |
| Создание фильма и валидация | 18 |
| Удаление фильма | 3 |
| Маршрутизация и HTTP-контракты | 7 |
| **Всего** | **43** |

Локальный прогон: **43 из 43 тестов успешно пройдены**. Количество тестов не является измерением процента покрытия кода.

### Организация тестов

- Сервер и HTTP-клиент создаются перед выполнением тестов каждого класса.
- Перед каждым тестом хранилище очищается, а счётчик идентификаторов сбрасывается.
- Проверки JSON-ответов и отправка HTTP-запросов переиспользуются через `BaseMoviesApiTest`.
- После завершения тестов сервер останавливается, а клиент закрывается.
- Проверяются позитивные сценарии, ошибки валидации, граничные значения, переполнение идентификаторов, некорректные маршруты и query-параметры.

### Запуск тестов

1. Остановить отдельно запущенный сервер, чтобы освободить порт 8080.
2. В IntelliJ IDEA выбрать каталог `src/test`, либо пакет `ru.practicum.moviehub.http` внутри тестового каталога.
3. Выполнить **Run 'All Tests'** или создать JUnit Run Configuration для всех тестов этого пакета.
4. Запускать тесты последовательно, без параллельного запуска тестовых классов, поскольку они используют общий номер порта.

<a name="skills"></a>

## 🎓 Полученные навыки

| Направление | Практический опыт |
|---|---|
| Core Java и OOP | Проектирование классов и перечислений, наследование, инкапсуляция, неизменяемые объекты, generics. |
| Collections и Stream API | Работа с `Map` и `List`, поиск через `Optional`, фильтрация потоков, возвращение неизменяемых коллекций. |
| HTTP и REST | Маршрутизация запросов, HTTP-методы, URI, заголовки, статусы и контракты API. |
| JSON и валидация | Сериализация с Gson, разбор входящих данных и проверки типов и граничных значений. |
| Java I/O и исключения | Работа с потоками, UTF-8, try-with-resources и преобразование ошибок в HTTP-ответы. |
| Проектирование | Декомпозиция ответственности, внедрение зависимостей через конструкторы, унификация обработки запросов. |
| TDD и интеграционные тесты | Цикл Red–Green–Refactor, изоляция тестовых данных и проверка контрактов через реальные HTTP-запросы. |
| Инженерный процесс | Анализ технического задания, поэтапные изменения в Git, Conventional Commits, Code Review и техническая документация. |

<a name="limitations"></a>

## Ограничения

- Коллекция хранится только в памяти и полностью теряется при перезапуске приложения.
- Сервис предназначен для локального использования и не включает авторизацию, постоянное хранилище или пользовательский интерфейс.
- Хранилище не гарантирует порядок записей в ответе и не рассчитано на конкурентную модификацию несколькими потоками.
- Тесты используют фиксированный порт 8080 и требуют последовательного выполнения.
