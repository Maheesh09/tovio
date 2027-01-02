# API

Java and Spring Boot. Owns users, organizations, permissions, meetings, results, usage and audit.

| Task | Command, from this folder |
|---|---|
| Build, test and check formatting | `./mvnw verify` |
| Fix formatting | `./mvnw spotless:apply` |
| Run outside Docker | `./mvnw spring-boot:run` |

You need Java 25. Tests also need Docker, because they start a real PostgreSQL. To run outside Docker, first start the database with `docker compose up -d --wait postgres` from the repository root.

| Health address | Meaning |
|---|---|
| `/actuator/health/liveness` | The process works. It stays up when the database is down. |
| `/actuator/health/readiness` | The API can serve requests, including the database connection. |

Database changes go in `src/main/resources/db/migration` as Flyway files, such as `V1__create_users.sql`.

## Errors

Every error uses the Problem Details format with two extra fields:

```json
{
  "title": "Conflict",
  "status": 409,
  "detail": "This email is already in use.",
  "code": "EMAIL_TAKEN",
  "correlationId": "7f0c1c1e-0d0a-4b7e-9d39-3f1f0f6f2b1a"
}
```

- `code` is stable, so the web app can depend on it. Throw `ApiException` to set one.
- `correlationId` also appears in the `X-Correlation-Id` response header and in every log line of that request.
- Validation errors add an `errors` list with the field and the message.
- Unexpected errors are logged in full, but the caller sees only a general message.
