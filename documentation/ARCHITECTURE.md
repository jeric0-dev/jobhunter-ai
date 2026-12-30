# JOBHUNTER AI — Architecture

## Component view

```text
Browser
  -> React + Vite assets served by Nginx :3000
  -> /api/* reverse proxy
  -> Spring Boot REST API :8080
       -> PostgreSQL 17 (jobs, profile, applications, questions, resumes)
       -> Ollama :11434 (chat and job explanation)
n8n :5678 -> scheduled HTTP workflows -> Spring Boot API
```

Published ports bind to `127.0.0.1` by default. Do not expose the stack publicly without authentication, TLS, rate limiting, secret management and a security review.

## Stack
Java 21, Spring Boot 3.5, Spring JDBC, PostgreSQL 17, Flyway, React, Vite, Nginx, Ollama, n8n and Docker Compose.

## Data model
Flyway migrations live under `backend/src/main/resources/db/migration/`. V1 creates the initial profile/job/application schema. V2 adds job archive/deletion fields, resume-version metadata, employer questions and application events.

## Chat flow
1. React posts `POST /api/assistant/chat` with role/content messages.
2. Spring checks that messages exist.
3. OllamaService sends up to the last 12 messages plus a candidate-context prompt to Ollama `/api/generate`.
4. The API returns `{ model, reply }`.
5. React renders the response.

Chat history is not persisted. Ollama is local-model inference, not web browsing.

## Job discovery
Only explicitly configured public Greenhouse and Lever identifiers are queried. LinkedIn, Naukri and Indeed are not scraped; import jobs from user-provided alerts/details.

## Application safety
v3.1 prepares and tracks application records; it does not submit third-party forms automatically. Never bypass CAPTCHA, authentication, anti-bot or access-control restrictions. Employer questions must be answered truthfully.
