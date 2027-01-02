# Infrastructure

Docker Compose and deployment files. The root `compose.yaml` includes the one in this folder, so run every command from the repository root.

| Service | Address on your machine | Used for |
|---|---|---|
| PostgreSQL 18 with pgvector | `localhost:5432` | All data, in separate `app` and `ai` schemas |
| Redis | `localhost:6379` | Job queue and login sessions |
| SeaweedFS | `localhost:8333` | S3-style storage for recordings |
| API | `localhost:8080` | Spring Boot service |

Ports are open only to your own machine. Passwords and ports come from `.env`.

| Task | Command |
|---|---|
| Start | `docker compose up -d --wait --build` |
| Stop and keep the data | `docker compose down` |
| Stop and delete all local data | `docker compose down -v` |
| Check isolation, storage and restarts | `infra/test.sh` |

`infra/test.sh` uses its own containers, volumes and ports, so it does not touch your data.

The database users are created only when the data volume is empty. After changing a database password in `.env` or editing `postgres/init.sh`, delete the local data and start again.
