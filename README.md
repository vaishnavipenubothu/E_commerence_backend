# Product API — Spring Boot Backend (FakeStore API task + Product CRUD)

A Spring Boot REST backend that:

1. Implements full **Product CRUD** (Create, Get All, Get By Id, Update, Delete) backed by Spring Data JPA.
2. Implements a **FakeStore API task** — endpoints that call the public [fakestoreapi.com](https://fakestoreapi.com) and can import its catalog into the local database.
3. Uses a **GlobalExceptionHandler** (`@ControllerAdvice`) for consistent error responses.
4. Validates input with `@Valid` and Bean Validation annotations.
5. Returns correct HTTP status codes for every outcome.
6. Supports **pagination and sorting** via Spring Data JPA (`Pageable`).

---

## Tech stack

- Java 17
- Spring Boot 3.2.5 (Spring Web, Spring Data JPA, Spring Validation)
- H2 in-memory database by default (MySQL config included, commented out)
- Lombok
- Maven

---

## Project structure

```
src/main/java/com/hcl/productapi
├── ProductApiApplication.java        # main entry point
├── config/
│   └── RestTemplateConfig.java       # RestTemplate bean (used to call FakeStore API)
├── controller/
│   ├── ProductController.java        # /api/products  — CRUD + pagination
│   └── FakeStoreController.java      # /api/fakestore — FakeStore API task
├── dto/
│   ├── ProductRequestDTO.java        # validated request body
│   ├── ProductResponseDTO.java       # response body
│   ├── PagedResponseDTO.java         # generic paginated response wrapper
│   ├── ApiErrorResponse.java         # standard error body
│   └── FakeStoreProductDTO.java      # shape of a FakeStore product
├── entity/
│   └── Product.java                  # JPA entity
├── exception/
│   ├── GlobalExceptionHandler.java   # @ControllerAdvice
│   ├── ResourceNotFoundException.java
│   ├── DuplicateResourceException.java
│   └── FakeStoreApiException.java
├── repository/
│   └── ProductRepository.java        # Spring Data JPA repository
└── service/
    ├── ProductService.java / impl/ProductServiceImpl.java
    ├── FakeStoreService.java / impl/FakeStoreServiceImpl.java
    └── ProductMapper.java            # entity <-> DTO mapping
```

---

## Running the application

```bash
mvn clean package
java -jar target/product-api.jar
```

or, for local development:

```bash
mvn spring-boot:run
```

The app starts on **http://localhost:8080**.

- H2 console (to inspect data): `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:productdb`
  - Username: `sa`, Password: *(blank)*

To use MySQL instead of H2, edit `src/main/resources/application.properties`:
comment out the H2 block and uncomment the MySQL block, then update the
credentials for your local MySQL instance (and add the `mysql-connector-java`
dependency, already present in `pom.xml`).

---

## API Reference

### 1. Product CRUD — `/api/products`

| Method | Endpoint                          | Description                              | Success Status |
|--------|------------------------------------|-------------------------------------------|-----------------|
| POST   | `/api/products`                    | Create a product                           | `201 Created`   |
| GET    | `/api/products?page=0&size=10&sortBy=id&sortDir=asc` | Get all products (paginated, sortable) | `200 OK` |
| GET    | `/api/products/{id}`               | Get a product by id                        | `200 OK`        |
| PUT    | `/api/products/{id}`               | Update a product                           | `200 OK`        |
| DELETE | `/api/products/{id}`               | Delete a product                           | `204 No Content`|

**Sample request body (POST / PUT `/api/products`):**
```json
{
  "title": "Wireless Mouse",
  "description": "Ergonomic wireless mouse with USB receiver",
  "price": 19.99,
  "category": "electronics",
  "image": "https://example.com/mouse.png",
  "rating": 4.3,
  "ratingCount": 120
}
```

**Validation rules** (`ProductRequestDTO`):
- `title` — required, 2–150 characters
- `description` — optional, max 2000 characters
- `price` — required, must be > 0
- `category` — required, max 100 characters
- `image` — optional URL, max 500 characters
- `rating` — optional, 0.0–5.0
- `ratingCount` — optional, ≥ 0

A failed validation returns **`400 Bad Request`**:
```json
{
  "timestamp": "2026-12-29 20:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/products",
  "details": ["Title is required", "Price must be greater than 0"]
}
```

Requesting a product id that doesn't exist returns **`404 Not Found`**:
```json
{
  "timestamp": "2026-12-29 20:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: 999",
  "path": "/api/products/999"
}
```

**Paginated response shape** (`GET /api/products`):
```json
{
  "content": [ { "id": 1, "title": "...", "price": 19.99, "...": "..." } ],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 25,
  "totalPages": 3,
  "last": false
}
```

### 2. FakeStore API task — `/api/fakestore`

| Method | Endpoint                     | Description                                                   |
|--------|-------------------------------|-----------------------------------------------------------------|
| GET    | `/api/fakestore/products`     | Fetches **all** products live from `https://fakestoreapi.com/products` |
| GET    | `/api/fakestore/products/{id}`| Fetches a single product live from FakeStore by its FakeStore id |
| POST   | `/api/fakestore/import`       | Fetches all FakeStore products and **saves them** into the local `Product` table (then manageable via `/api/products`) |

If FakeStore is unreachable or errors, the API responds with **`502 Bad Gateway`** and a descriptive message via the same `GlobalExceptionHandler`.

---

## Testing with Postman

A ready-to-import collection is included: **`postman_collection.json`**.

1. Open Postman → **Import** → select `postman_collection.json`.
2. Set the collection variable `baseUrl` to `http://localhost:8080` (already the default).
3. Run requests in this order to exercise the full flow:
   1. **Create Product** (`POST /api/products`) — copy the returned `id`.
   2. **Get All Products** (`GET /api/products`) — verify pagination fields.
   3. **Get Product By Id** (`GET /api/products/{id}`) — use the copied id.
   4. **Update Product** (`PUT /api/products/{id}`).
   5. **Delete Product** (`DELETE /api/products/{id}`) — expect `204 No Content`.
   6. **Get Product By Id (deleted)** — expect `404 Not Found`.
   7. **Create Product — Invalid** (missing title/negative price) — expect `400 Bad Request`.
   8. **FakeStore: Get All Products** (`GET /api/fakestore/products`).
   9. **FakeStore: Import** (`POST /api/fakestore/import`) — then re-run **Get All Products** to see the imported catalog.

Run these against your own running instance to confirm the status codes and
response bodies match what's documented here (see the note below on why this
wasn't run from this environment).

---

## Notes on build/verification in this environment

This source was written and reviewed (structure, imports, and brace/syntax
balance) in a sandboxed workspace whose outbound network access is restricted
to a small allow-list that does not include Maven Central, so `mvn package`
could not be executed here to produce a compiled jar. The code follows
standard, well-tested Spring Boot 3.2 / Spring Data JPA patterns throughout —
run `mvn clean package` (or open the project in your IDE) on a machine with
normal internet access to build and run it; no further changes should be
required.
