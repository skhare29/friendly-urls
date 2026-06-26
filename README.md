# RestingCursor

A Spring Boot REST API that shortens long URLs into compact links, persists mappings in H2, and redirects visitors to the original destination.

## Features

- Create tiny URLs from full `http://` or `https://` links
- Idempotent creation — submitting the same original URL returns the existing mapping
- Look up a tiny URL by original URL
- HTTP 302 redirect from `/t/{code}` to the original URL
- Interactive API docs via Swagger UI
- Persistent file-based H2 storage for local development

## Tech stack

- Java 17
- Spring Boot 3.4
- Spring Web & Spring Data JPA
- H2 Database
- SpringDoc OpenAPI (Swagger UI)
- Lombok
- Maven

## Requirements

- Java 17+
- Maven 3.9+ (or use the included `./mvnw` wrapper)

## Quick start

```bash
./mvnw spring-boot:run
```

The server starts at [http://localhost:8080](http://localhost:8080).

URL mappings are stored in `./data/tinyurl.mv.db` (created automatically on first run).

## API documentation (Swagger)

With the app running, open the interactive docs:

| Resource | URL |
|----------|-----|
| Swagger UI | [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) |
| OpenAPI JSON | [http://localhost:8080/api-docs](http://localhost:8080/api-docs) |

Use Swagger UI to browse endpoints, inspect request/response schemas, and try calls from the browser.

## API reference

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/hello` | Returns a greeting message |
| POST | `/api/urls` | Create a tiny URL from an original URL |
| GET | `/api/urls?originalUrl={url}` | Look up the tiny URL for an original URL |
| GET | `/t/{code}` | Redirect to the original URL |

### Create a tiny URL

```bash
curl -X POST http://localhost:8080/api/urls \
  -H "Content-Type: application/json" \
  -d '{"originalUrl":"https://example.com/long/path"}'
```

Response (`201 Created`):

```json
{
  "originalUrl": "https://example.com/long/path",
  "tinyUrl": "http://localhost:8080/t/1",
  "tinyCode": "1"
}
```

### Look up a tiny URL by original URL

```bash
curl "http://localhost:8080/api/urls?originalUrl=https%3A%2F%2Fexample.com%2Flong%2Fpath"
```

Response (`200 OK`):

```json
{
  "originalUrl": "https://example.com/long/path",
  "tinyUrl": "http://localhost:8080/t/1",
  "tinyCode": "1"
}
```

### Redirect via tiny URL

```bash
curl -I http://localhost:8080/t/1
```

Returns `302 Found` with a `Location` header pointing to the original URL.

### Error responses

| Status | When |
|--------|------|
| `400 Bad Request` | Missing, blank, or invalid original URL (must start with `http://` or `https://`) |
| `404 Not Found` | No mapping exists for the given original URL or tiny code |

## Build & test

```bash
./mvnw clean package
./mvnw test
```

## Configuration

Key settings in `src/main/resources/application.properties`:

| Property | Default | Description |
|----------|---------|-------------|
| `server.port` | `8080` | HTTP port |
| `app.base-url` | `http://localhost:8080` | Base URL used when building tiny links in responses |
| `spring.datasource.url` | `jdbc:h2:file:./data/tinyurl` | H2 database file location |

## H2 Console

When running locally, the H2 console is available at [http://localhost:8080/h2-console](http://localhost:8080/h2-console).

- JDBC URL: `jdbc:h2:file:./data/tinyurl`
- Username: `sa`
- Password: *(empty)*

## Project structure

```
src/main/java/com/restingcursor/
├── config/          OpenAPI / Swagger configuration
├── controller/      REST endpoints
├── dto/             Request and response models
├── entity/          JPA entities
├── exception/       API error types
├── repository/      Spring Data repositories
├── service/         Business logic
└── util/            Base62 encoding helper
```

## License

This project is provided as-is for development and learning purposes.
