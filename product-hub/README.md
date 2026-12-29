# Product Hub API

A Java/Spring Boot REST API for maintaining a local product catalogue. It supports
product creation, retrieval, updates, deletion, pagination, sorting, text search,
category filtering, request validation, and a read-only integration with FakeStore API.

> **Source and attribution:** This project was prepared by modifying the supplied
> Product Hub source archive. The original Java package namespace (`com.soumith`) has
> been retained. Before publishing, add the original author's/source URL and confirm
> that you have permission to redistribute and modify the supplied source.

## Technology

- Java 17+
- Spring Boot 3.4.5
- Spring Web and Spring Data JPA
- Bean Validation
- H2 database
- RestClient for FakeStore API
- JUnit 5 and Spring Boot Test

## Run locally

Requirements: JDK 17+ and Maven 3.9+.

```bash
mvn clean test
mvn spring-boot:run
```

The API listens on `http://localhost:8080`.

Local development uses a file-backed H2 database at `./data/producthub`, so records
remain available after restarting the application. The `data/` directory is ignored
by Git. Automated tests use a separate in-memory database and recreate its schema.

## Local product endpoints

Base path: `/api/products`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/products` | Create a product |
| GET | `/api/products` | List products with pagination and sorting |
| GET | `/api/products/{id}` | Retrieve one product |
| PUT | `/api/products/{id}` | Replace editable product fields |
| DELETE | `/api/products/{id}` | Delete a product |

### Search, filter, pagination, and sorting

`GET /api/products` accepts these optional query parameters:

| Parameter | Default | Description |
|---|---|---|
| `keyword` | none | Case-insensitive search in title and description |
| `category` | none | Case-insensitive exact category filter |
| `page` | `0` | Zero-based page number |
| `size` | `10` | Page size from 1 to 100 |
| `sortBy` | `id` | One of `id`, `title`, `price`, `category` |
| `direction` | `asc` | `asc` or `desc` |

Example:

```http
GET /api/products?keyword=wireless&category=electronics&page=0&size=10&sortBy=price&direction=asc
```

Search and category filters can be combined with pagination and sorting.

### Example create/update body

```json
{
  "title": "Wireless Mechanical Keyboard",
  "price": 2499.00,
  "category": "electronics",
  "description": "Compact keyboard with tactile switches and USB-C connectivity.",
  "imageUrl": "https://example.com/keyboard.jpg"
}
```

Title, category, and description are required. Price must be positive and have no
more than two decimal places. Image URL is optional and must use HTTP or HTTPS when
supplied.

## FakeStore integration

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/fakestore/products` | Retrieve the external product list |
| GET | `/api/fakestore/products/{id}` | Retrieve one external product |

These endpoints call `https://fakestoreapi.com`. They require an internet connection.
External records are not stored in or mixed with the local catalogue.

## Error handling

The API returns a consistent error structure through `GlobalExceptionHandler`:

- `400 Bad Request` for invalid request data or pagination/sorting parameters.
- `404 Not Found` when a local product ID does not exist.
- `502 Bad Gateway` when the external FakeStore service is unavailable.
- `500 Internal Server Error` for unexpected server errors.

## Configuration

The following environment variables can override local defaults:

| Variable | Default | Purpose |
|---|---|---|
| `SERVER_PORT` | `8080` | HTTP server port |
| `DATABASE_URL` | `jdbc:h2:file:./data/producthub;AUTO_SERVER=TRUE` | JDBC connection URL |
| `DATABASE_USERNAME` | `sa` | Database username |
| `DATABASE_PASSWORD` | empty | Database password |
| `FAKESTORE_BASE_URL` | `https://fakestoreapi.com` | External API base URL |

Do not commit credentials, local database files, or environment-specific secrets.

## Postman

Import `postman/Product-Hub.postman_collection.json` into Postman and set its
`baseUrl` collection variable to `http://localhost:8080`. The collection includes
CRUD, validation, pagination, and FakeStore requests. Run the delete request last.

## Project structure

```text
src/main/java/.../
  client/       External FakeStore adapter
  config/       HTTP client configuration
  controller/   REST endpoints
  dto/          Request and response contracts
  entity/       JPA product entity
  exception/    API exceptions and error responses
  repository/   Database access and search query
  service/      Product business logic
src/main/resources/
  application.properties
src/test/
  java/         Integration and context tests
  resources/    Isolated test database configuration
postman/        API request collection
```

## Current scope and limitations

- Authentication and role-based access control are not implemented.
- The local H2 database is intended for learning and local demonstrations; production
  deployment should use a managed database and an appropriate migration strategy.
- FakeStore integration is read-only.
- Automated tests are included, but run `mvn clean test` in your environment and
  verify the Postman collection before treating the project as tested.
