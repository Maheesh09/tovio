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
