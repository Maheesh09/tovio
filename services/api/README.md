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
