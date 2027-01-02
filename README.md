# Tovio

Upload a meeting recording. Get the decisions and action items, each with the exact moment that proves it.

Many tools summarise meetings. Tovio focuses on **proof**: every decision and action item links to the part of the recording that supports it, and unsupported items are flagged for a person to review.

> **Status:** early development. Only the local infrastructure and an API with health checks run so far.

## How it works

1. The browser uploads a recording straight to object storage.
2. The API records the job and hands it to the AI service.
3. A worker transcribes the audio and labels the speakers.
4. Agents extract topics, decisions and action items, each with transcript evidence.
5. Ordinary code checks the evidence, then a verification step asks whether it supports the claim.
6. A person accepts, edits or rejects each item.

```mermaid
flowchart LR
  Web[React web app] --> API[Spring Boot API]
  Web -->|presigned upload and playback| Store[(Object storage)]
  API --> DB[(PostgreSQL: app schema)]
  API --> Redis[(Redis)]
  API -->|start job| AI[FastAPI AI service]
  AI --> Redis
  Redis --> Worker[Celery worker with LangGraph]
  Worker --> AIDB[(PostgreSQL: ai schema)]
  Worker --> Store
  Worker --> STT[Speech-to-text provider]
  Worker --> LLM[Language model provider]
  Worker -->|results| API
```

The AI service cannot read or write the `app` schema. It sends results to the API, which validates and saves them, so all permission rules live in one place.

## Run it

**In the cloud, with nothing to install:** on GitHub, choose **Code > Codespaces > Create codespace**. Docker and the `.env` file are ready when it opens. Then run:

```bash
docker compose up -d --wait --build
```

**On your own machine:** install Docker, then run:

```bash
cp .env.example .env
docker compose up -d --wait --build
```

Check that the API answers at <http://localhost:8080/actuator/health>.

See [`infra`](infra) for the services, ports and checks.

## Repository

| Folder | Content |
|---|---|
| [`apps/web`](apps/web) | React web app |
| [`services/api`](services/api) | Spring Boot API: users, organizations, permissions, meetings, results |
| [`services/ai`](services/ai) | FastAPI service and Celery worker: transcription, agents, verification |
| [`contracts`](contracts) | OpenAPI files for the public and internal APIs |
| [`evaluation`](evaluation) | Evaluation data notes, labels, scoring code, results |
| [`infra`](infra) | Docker Compose and deployment files |
| [`docs`](docs) | Decision log and later ideas |

## Licence

No open-source licence is granted. You may read the code, but all rights are reserved.
