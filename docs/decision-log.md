# Decision log

Small decisions made while building, newest last. Each one says what was chosen and why.

| Date | Decision | Reason |
|---|---|---|
| 2027-01-02 | TypeScript 6, not 7 | The current `typescript-eslint` does not support TypeScript 7. |
| 2027-01-02 | Small handwritten API client in M0 | The `openapi-typescript` generator needs TypeScript 5, and there is almost no API to generate from yet. |
| 2027-01-02 | Testcontainers for database tests | Tests run against real PostgreSQL, so they catch what an in-memory database would hide. |
| 2027-01-02 | Spotless, Ruff, ESLint and Prettier for style | Style is checked by tools, so reviews can focus on behaviour. |
| 2027-01-02 | pytest, Vitest and Testing Library for tests | They are the common choices for FastAPI and for React with Vite. |
| 2027-01-02 | Create the `app` and `ai` database users together | PostgreSQL runs setup scripts only on an empty volume. Adding a user later would force a reset of local data. |
| 2027-01-02 | Add Alembic in M3 | The `ai` schema has no tables before then. |
| 2027-01-02 | Support GitHub Codespaces as well as a local machine | The full stack is heavy for a laptop with 8 GB RAM, and Codespaces runs the same Compose files. |
| 2027-01-02 | Force LF line endings | Scripts with Windows line endings fail inside Linux containers. |
| 2027-01-02 | The service Compose file lives in `infra/`, and a small root `compose.yaml` includes it | Deployment files stay together, and `docker compose up` still works from the root. |
| 2027-01-02 | Each database user owns its own schema, and nobody else has rights on it | The database enforces the boundary between the services, even if the code has a bug. |
| 2027-01-02 | No Redis password in local development | The port is open only to the machine itself. Deployed Redis gets its own settings in M5. |
| 2027-01-02 | SeaweedFS telemetry is off | It sends usage statistics to an outside server by default. |
| 2027-01-02 | Codespaces uses the standard `universal` image | It includes Docker, and GitHub does not count its storage against the free allowance. |
| 2027-01-02 | Readiness includes the database, liveness does not | Restarting the API would not repair a database outage. |
| 2027-01-02 | API tests use the real database setup script and the limited `tovio_app` user | A missing permission fails in a test, not after deployment. |
| 2027-01-02 | Plain JDBC starter for now | M0 has no tables. The choice of data access library belongs with the first table in M1. |
| 2027-01-02 | No empty first migration | Flyway already creates its history table. The first real table gets `V1`. |
| 2027-01-02 | A caller's correlation ID is accepted only if it is 8 to 64 letters, digits or hyphens | The ID is written to the logs, so free text could forge log lines. |
| 2027-01-02 | JSON logs in Docker, plain text when run directly | Machines read the first, a developer reads the second. |
