# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Quick Start

**Complete dev sanity check (build + test + start + health check):**
```bash
/sanity-check
```
Or manually:
```bash
bash .claude/scripts/dev-ready.sh
```
This skill builds the project, runs all tests, starts the app, waits for it to be ready, and verifies the health API. Runs the app in the foreground so you can see logs and Ctrl+C to stop.

**Manual commands:**

```bash
# Build and run
./mvnw spring-boot:run

# Run all tests
./mvnw test

# Run a single test
./mvnw test -Dtest=UrlControllerTest#createTinyUrl_returnsTinyUrl

# Build JAR
./mvnw clean package
```

The app starts at `http://localhost:8080`. Swagger UI is at `/swagger-ui/index.html`.

## Architecture Overview

RestingCursor is a Spring Boot REST API for creating and resolving shortened URLs. The architecture follows standard Spring patterns:

- **Controllers** (`controller/`): REST endpoints for creating URLs (`UrlController`), resolving redirects (`RedirectController`), and health checks (`HelloController`)
- **Service** (`TinyUrlService`): Core business logic for URL creation, lookup, and resolution
- **Repository** (`UrlMappingRepository`): Spring Data JPA interface for database queries
- **Entity** (`UrlMapping`): JPA entity representing a URL mapping with `id`, `originalUrl`, `tinyCode`, and `createdAt`
- **DTOs** (`CreateUrlRequest`, `UrlResponse`): Request/response models
- **Config** (`WebConfig`, `OpenApiConfig`): CORS configuration and Swagger/OpenAPI documentation setup

## How Tiny URLs Work

Tiny codes are generated using **Base62 encoding** of the database record ID:

1. When creating a URL, a new `UrlMapping` is saved (gets auto-increment ID)
2. `Base62.encode(id)` converts the ID to a compact alphanumeric code (e.g., ID 1 → "1", ID 62 → "10")
3. The code is stored back in the database and returned to the user

For `/t/{code}` redirects, the reverse lookup queries `url_mapping` table by `tiny_code`.

## Key Files and Responsibilities

| File | Purpose |
|------|---------|
| `TinyUrlService.java` | Orchestrates URL creation (idempotent), lookup, and resolution; validates URLs |
| `RedirectController.java` | GET `/t/{code}` endpoint; returns 302 redirect with Location header |
| `UrlController.java` | POST/GET `/api/urls` endpoints for creating and looking up URLs |
| `UrlMapping.java` | JPA entity; table schema: `id` (PK), `original_url`, `tiny_code` (unique), `created_at` |
| `Base62.java` | Encodes long integers to Base62 alphabet (0-9, A-Z, a-z) |

## Database

- **Type**: H2 (file-based, persisted to `./data/tinyurl.mv.db`)
- **Console**: http://localhost:8080/h2-console (username: `sa`, empty password)
- **Initialization**: DDL managed by Hibernate (`ddl-auto: none`); schema creation handled by Spring Data JPA on first run

## Configuration

Key properties in `application.properties`:

| Property | Default | Notes |
|----------|---------|-------|
| `server.port` | `8080` | API server port |
| `app.base-url` | `http://localhost:8080` | Used in responses to build tiny URL links |
| `app.cors.allowed-origins` | `http://localhost:3000` | Allows cross-origin requests from this origin (e.g., frontend dev server) |

## Testing

Tests use **Spring Boot Test + MockMvc** for integration testing:
- `@SpringBootTest`: Loads full application context
- `@AutoConfigureMockMvc`: Injects MockMvc for making requests without starting a server
- `@ActiveProfiles("test")`: Uses test configuration if present

Test file: `src/test/java/com/restingcursor/controller/UrlControllerTest.java`

Key test scenarios: creating URLs, idempotency (duplicate URLs return same code), validation, redirects, 404 handling.

## URL Validation

Original URLs must:
- Be non-null and non-blank
- Start with `http://` or `https://`

Invalid requests return `400 Bad Request`. Non-existent tiny codes return `404 Not Found`.

## Error Handling

Exceptions are mapped to HTTP status codes via `@ResponseStatus` annotations:
- `UrlNotFoundException` → 404 Not Found
- `InvalidUrlException` → 400 Bad Request

## Idempotency

Creating a tiny URL for the same original URL twice returns the same mapping (checked via `findByOriginalUrl` before creating new records).
