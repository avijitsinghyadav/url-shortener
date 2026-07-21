# Take-Home Exercise Write-up

## 1. What did I ask the AI to do, and what did I write or decide myself?

I used ChatGPT as a development assistant throughout the project. I primarily used it to discuss the overall architecture, review my implementation, generate boilerplate code where appropriate, improve documentation, and suggest unit test cases.

I made the key implementation decisions myself, including the project structure, REST API design, entity model, database schema, exception handling, logging strategy, and short-code generation approach. I also integrated all components, verified the application manually, debugged issues, and ensured the final implementation met the assignment requirements.

Every AI-generated suggestion was reviewed, modified where necessary, and tested before being included in the project.

---

## 2. Where did I override, correct, or discard the AI's output?

During development, I encountered several situations where the initial AI suggestions required changes:

- I corrected package naming mismatches that caused compilation issues.
- I fixed PostgreSQL persistence issues related to entity mapping and database constraints.
- I modified the Base62 encoder unit tests after realizing the implementation used a different (but valid) Base62 alphabet ordering than initially assumed.
- I adjusted exception handling and validation to better fit the project requirements.
- I refined the project documentation to accurately describe the implemented behavior instead of using generic templates.

These changes helped ensure that the final solution was fully functional and reflected my own understanding of the implementation.

---

## 3. Biggest trade-offs and alternatives considered

### Base62 short-code generation

I chose to generate short codes using the database-generated numeric ID encoded in Base62. This guarantees uniqueness without requiring collision checks.

An alternative would have been generating random Base62 strings and checking for collisions before saving, but this adds additional database lookups and complexity.

### Duplicate URL behavior

I decided that submitting the same original URL multiple times generates a new short URL each time.

Another valid approach would be to return an existing short URL for duplicate inputs, but generating new mappings keeps the implementation simple and avoids additional lookup logic.

### Database choice

I used PostgreSQL because it provides reliable persistence and is well suited for production-style applications.

For a small prototype, an in-memory database like H2 could have simplified setup, but PostgreSQL better reflects a real-world deployment.

---

## 4. What would I do with another day?

With additional time, I would extend the service by adding:

- Click analytics for each shortened URL.
- URL expiration support.
- Redis caching for faster redirect lookups.
- Flyway or Liquibase for database schema versioning.
- Integration tests using Testcontainers.
- Rate limiting to prevent abuse.
- Docker support for easier deployment.

These improvements would make the application more production-ready while keeping the current design largely unchanged.

---

This exercise was a good opportunity to build a complete backend service while using AI as a productivity tool. I made sure to understand, verify, and test every part of the implementation before considering it complete.