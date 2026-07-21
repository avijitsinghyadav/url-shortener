# URL Shortener Service

A RESTful URL Shortener service built using **Spring Boot** and **PostgreSQL**. The application allows users to generate shortened URLs, create custom aliases, and redirect short URLs to their original destinations.

---

## Features

- Shorten long URLs
- Support custom aliases
- Redirect short URLs to original URLs
- Collision-free Base62 short code generation
- Input validation
- Global exception handling
- Logging using SLF4J
- Unit tests with JUnit 5 and Mockito

---

## Tech Stack

| Technology | Version |
|------------|----------|
| Java | 17 |
| Spring Boot | 4.x |
| Spring Data JPA | Latest |
| PostgreSQL | 16 |
| Maven | 3.x |
| JUnit 5 | Latest |
| Mockito | Latest |

---

## Project Structure

```
src
├── controller
├── dto
├── entity
├── exception
├── repository
├── service
├── util
└── test
```

---

## Architecture

```
Client
   │
   ▼
Controller
   │
   ▼
Service
   │
   ▼
Repository
   │
   ▼
PostgreSQL
```

The project follows a layered architecture that separates presentation, business logic, and persistence.

---

## Database Schema

### url_mapping

| Column | Type |
|---------|------|
| id | BIGINT |
| original_url | VARCHAR |
| short_code | VARCHAR (Unique) |
| created_at | TIMESTAMP |

---

## API Endpoints

### Create Short URL

**POST**

```
/shorten
```

Request

```json
{
    "url": "https://www.google.com"
}
```

Response

```json
{
    "shortUrl": "http://localhost:8080/2"
}
```

---

### Create Custom Alias

Request

```json
{
    "url": "https://www.google.com",
    "alias": "google"
}
```

Response

```json
{
    "shortUrl": "http://localhost:8080/google"
}
```

---

### Redirect

**GET**

```
/{shortCode}
```

Example

```
GET /google
```

Response

```
302 Found
```

Redirects the client to the original URL.

---

## Running the Project

### Clone Repository

```bash
git clone <repository-url>
```

### Configure PostgreSQL

Create database

```sql
CREATE DATABASE url_shortener;
```

Update

```
application.properties
```

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/url_shortener
spring.datasource.username=<username>
spring.datasource.password=<password>
```

---

### Run

```bash
./mvnw spring-boot:run
```

---

## Running Tests

```bash
./mvnw test
```

---

## Design Decisions

### Why Base62?

Base62 uses digits, lowercase letters, and uppercase letters, producing compact, URL-friendly identifiers.

### Why PostgreSQL?

- ACID compliant
- Reliable indexing
- Strong consistency
- Excellent Spring Boot support

### Why Two Saves?

The database generates a unique ID during the first save. That ID is converted into a Base62 short code and stored during the second save. This guarantees unique short codes without collision checks.

### Duplicate URLs

If the same URL is shortened multiple times without a custom alias, a new short URL is generated each time. This behavior was chosen intentionally and documented.

---

## Future Improvements

- URL expiration
- Click analytics
- Redis caching
- Rate limiting
- User authentication
- QR Code generation
- Custom domains

---

## Testing

The project includes unit tests for

- URL shortening service
- Base62 encoder

using **JUnit 5** and **Mockito**.

---

## Author

Avijit Singh Yadav

## Assumptions

- Every generated short URL is unique.
- Custom aliases must be unique.
- Short URLs do not expire.
- Duplicate original URLs generate new short URLs unless a custom alias is specified.
- Only HTTP and HTTPS URLs are supported.

---

## Scalability Considerations

The current implementation is designed for simplicity and correctness. In a production environment, the following enhancements could improve scalability:

- Redis caching for frequently accessed URLs.
- Read replicas for high read traffic.
- Database sharding for large datasets.
- Load balancing across multiple application instances.
- Flyway/Liquibase for schema migrations.