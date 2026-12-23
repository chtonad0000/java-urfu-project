# Медиапортал

REST API для управления статьями, видео и подкастами с эпизодами.

Java 21, Spring Boot, PostgreSQL 16, Flyway, Redis 7.

## Запуск

Требуются Docker с Compose v2 и свободный порт `8080`. Команда запуска выполняется из корня проекта.

```bash
docker compose up --build -d
```

- [Список статей](http://localhost:8080/api/articles)
- [Swagger UI](http://localhost:8080/swagger-ui.html)
- [OpenAPI](http://localhost:8080/v3/api-docs) · [Файл спецификации](docs/openapi.json)

Для остановки выполните `docker compose down`. Данные PostgreSQL сохраняются.

## API

Для `/api/articles`, `/api/videos` и `/api/podcasts` доступны `GET` и `POST`. Для работы с одним материалом добавьте `/{id}` к пути и используйте `GET`, `PUT` или `DELETE`.

`PUT` заменяет материал целиком, включая список эпизодов подкаста. Чтение по ID кешируется на 10 минут. Обновление и удаление сбрасывают кеш.

`GET /api/popular` возвращает до 10 материалов по числу просмотров с начала текущего часа UTC.

## Демонстрация

Импортируйте [коллекцию Postman](postman/media-portal.postman_collection.json) и выберите **Run collection**. По умолчанию `baseUrl` равен `http://localhost:8080`.

Коллекция создаёт, читает и обновляет материалы, проверяет рейтинг и ошибки валидации. Затем удаляет созданные материалы и проверяет ответ `404` при повторном чтении.

## Тесты

Для запуска нужны JDK 21 и Docker. Testcontainers запускает PostgreSQL и Redis.

```bash
./mvnw clean verify
```
