# JOBHUNTER AI v3.1 — Active Release

Local-first job discovery, matching, application preparation, question management, resume-version management and an Ollama-powered career chatbot.

## Features

- Candidate profile for Java Backend Developer search (3+ years, ₹12–18 LPA target, 60-day notice period).
- Public Greenhouse and Lever discovery when verified identifiers are configured.
- Manual job import, deterministic matching and local Ollama job explanation.
- Job edit, soft delete, bulk delete, clear-all and archive.
- Application preparation and status tracking.
- Employer question queue and answer/review workflow.
- Resume version text and metadata management.
- AI Chatbot for career guidance, Java/backend learning, interview preparation and application-tool help.
- n8n workflow examples.

## Requirements

Ubuntu 24.04, Docker Engine, Docker Compose plugin, 16 GB RAM recommended. CPU-only Ollama is supported but slower. Default model: `qwen2.5:3b`.

## First installation

```bash
cp .env.example .env
openssl rand -hex 24
openssl rand -hex 32
nano .env
```

Set the first value as `POSTGRES_PASSWORD`, the second as `N8N_ENCRYPTION_KEY`, and keep `COMPOSE_PROJECT_NAME=jobhunter-ai`.

```bash
sudo docker compose up -d --build
sudo docker compose exec ollama ollama pull qwen2.5:3b
sudo docker compose ps
curl http://localhost:8080/api/health
```

## Upgrade from v2.1

Stop the old stack without deleting volumes, copy the known-good `.env` into this folder and retain `COMPOSE_PROJECT_NAME=jobhunter-ai`. Full instructions: `../../documentation/INSTALLATION.md`.

## Services

- Dashboard: http://localhost:3000
- n8n: http://localhost:5678
- Backend health: http://localhost:8080/api/health
- Ollama: http://localhost:11434

## Documentation

- [Installation and upgrade](../../documentation/INSTALLATION.md)
- [User guide](../../documentation/USER_GUIDE.md)
- [Architecture](../../documentation/ARCHITECTURE.md)
- [API reference](../../documentation/API_REFERENCE.md)
- [GitHub publishing guide](../../documentation/GITHUB.md)
- [Roadmap](../../documentation/ROADMAP.md)

## Limitations

The chatbot is local-model based and does not browse the web or fetch live jobs. Resume Manager stores text and metadata; binary PDF/DOCX parsing is not included. Live employer-form detection and automatic third-party application submission are not included. Submission remains human-approved. Never bypass CAPTCHA, authentication or platform restrictions.
