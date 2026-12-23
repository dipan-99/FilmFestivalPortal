# Film Festival Submission Portal

Spring Boot REST API for managing filmmaker profiles and their draft film entries, persisted in PostgreSQL with Spring Data JPA.

## Tech Stack

- Java 21
- Spring Boot 4.2.1 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- PostgreSQL
- Lombok

## Database & Setup Instructions

1. Ensure PostgreSQL is running on `localhost:5432` with database `filmfestival_db` and user `spring_user`:
   ```sql
   CREATE DATABASE filmfestival_db;
   CREATE USER spring_user WITH PASSWORD 'your_password';
   GRANT ALL PRIVILEGES ON DATABASE filmfestival_db TO spring_user;
   ```
2. Export the database password environment variable:
   ```bash
   export SPRING_DATASOURCE_PASSWORD='your_password'
   ```
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Run unit tests:
   ```bash
   ./mvnw test
   ```

## DTO & Update Design Decisions

- **Entity isolation**: Controllers only accept request DTOs and return response DTOs (`FilmmakerProfileResponse`, `FilmEntryResponse`). JPA entities (`FilmmakerProfile`, `FilmEntry`) remain within the service and persistence layers.
- **Create (`POST`)**: Uses `FilmmakerProfileCreateRequest` and `FilmEntryCreateRequest`. All required fields are validated with Jakarta Bean Validation (`@NotBlank`, `@Email`, `@NotNull`).
- **Replace (`PUT`)**: Uses `FilmmakerProfileReplaceRequest` and `FilmEntryReplaceRequest`. Supplies the full editable state of the resource; missing or invalid fields return `400 Bad Request`. Generated `id` values are always preserved.
- **Partial Update (`PATCH`)**: Uses `FilmmakerProfilePatchRequest` and `FilmEntryPatchRequest`.
  - **Explicit `null` handling**: In JSON request bodies, both omitted fields and fields explicitly set to `null` deserialize to `null` in the Java record. Any `null` field is treated as "not provided for update" and the existing persisted value is preserved.
  - **Blank string validation**: If a string field (`name`, `email`, `bio`, `title`, `synopsis`) or any tag element is provided as non-null but blank (`""` or whitespace), the service rejects the request with `400 Bad Request`.
  - **Email uniqueness**: `POST`, `PUT`, and `PATCH` on profiles check `findByEmailIgnoreCase` and return `409 Conflict` if another profile already uses that email.
- **Owner validation**: Creating, replacing, or patching a `FilmEntry` with a `filmmakerId` verifies the `FilmmakerProfile` exists (`404 Not Found` otherwise). `GET /api/listings/by-owner/{ownerId}` checks that the profile exists before querying `findByOwner_Id` (`404 Not Found` if unknown).

## Endpoints & Examples

### Filmmaker Profiles (`/api/profiles`)

| Method | Path | Description | Status Codes |
| --- | --- | --- | --- |
| `POST` | `/api/profiles` | Create profile | `201`, `400`, `409` |
| `GET` | `/api/profiles` | List all profiles | `200` |
| `GET` | `/api/profiles/{id}` | Get profile by ID | `200`, `404` |
| `PUT` | `/api/profiles/{id}` | Replace profile | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/profiles/{id}` | Partially update profile | `200`, `400`, `404`, `409` |
| `GET` | `/api/profiles/search?tag=...` | Case-insensitive exact tag search | `200`, `400` |

Create Mira Sen:
```bash
curl -i -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Mira Sen",
    "email": "mira@example.test",
    "bio": "Independent documentary filmmaker",
    "genreTags": ["documentary"]
  }'
```

Patch only `bio` (preserves `name`, `email`, `genreTags`; explicit `null` is ignored):
```bash
curl -i -X PATCH http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{
    "bio": "Award-winning independent documentary filmmaker",
    "name": null
  }'
```

Search by tag (mixed-case):
```bash
curl -i "http://localhost:8080/api/profiles/search?tag=DoCuMeNtArY"
```

### Film Entries (`/api/listings`)

| Method | Path | Description | Status Codes |
| --- | --- | --- | --- |
| `POST` | `/api/listings` | Create film entry | `201`, `400`, `404` |
| `GET` | `/api/listings` | List all film entries | `200` |
| `GET` | `/api/listings/{id}` | Get film entry by ID | `200`, `404` |
| `PUT` | `/api/listings/{id}` | Replace film entry | `200`, `400`, `404` |
| `PATCH` | `/api/listings/{id}` | Partially update film entry | `200`, `400`, `404` |
| `GET` | `/api/listings/search?tag=...` | Case-insensitive exact tag search | `200`, `400` |
| `GET` | `/api/listings/by-owner/{ownerId}` | List entries by owner | `200`, `404` |

Create Night Market under Mira Sen (`filmmakerId: 1`):
```bash
curl -i -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Night Market",
    "synopsis": "Short documentary about an evening market",
    "tags": ["short-film"],
    "filmmakerId": 1
  }'
```

Retrieve listings by owner:
```bash
curl -i http://localhost:8080/api/listings/by-owner/1
```

## Verification Results

### Automated Controller Tests (`./mvnw test`)
- `FilmmakerProfileControllerTest`: 8 tests run, 0 failures, 0 errors, 0 skipped
  - `POST /api/profiles` -> `201 Created`, `400 Bad Request` on invalid input, `409 Conflict` on duplicate email
  - `GET /api/profiles` -> `200 OK`
  - `GET /api/profiles/{id}` -> `404 Not Found` when missing
  - `PUT /api/profiles/{id}` -> `200 OK`
  - `PATCH /api/profiles/{id}` -> `200 OK`
  - `GET /api/profiles/search?tag=DoCuMeNtArY` -> `200 OK`
- `FilmEntryControllerTest`: 9 tests run, 0 failures, 0 errors, 0 skipped
  - `POST /api/listings` -> `201 Created`, `404 Not Found` when owner missing
  - `GET /api/listings` -> `200 OK`
  - `GET /api/listings/{id}` -> `200 OK`
  - `PUT /api/listings/{id}` -> `200 OK`
  - `PATCH /api/listings/{id}` -> `200 OK`
  - `GET /api/listings/search?tag=SHORT-FILM` -> `200 OK`
  - `GET /api/listings/by-owner/{ownerId}` -> `200 OK` for valid owner, `404 Not Found` for missing owner

### Postman Collection
Import [postman_collection.json](./postman_collection.json) into Postman to run all happy-path, mixed-case search, update, and error-case requests against `http://localhost:8080`.
