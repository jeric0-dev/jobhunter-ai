# JOBHUNTER AI v2.1 — Release Guide

Adds job edit/delete/archive, employer question tracking, resume-version metadata and application status management.

## Installation

1. Install Docker Engine and Docker Compose on Ubuntu 24.04.
2. Enter `releases/v2.1/jobhunter-ai/` from the repository root.
3. Create `.env` and generate secrets:

```bash
cp .env.example .env
openssl rand -hex 24
openssl rand -hex 32
nano .env
```

Set the first generated value as `POSTGRES_PASSWORD` and the second as `N8N_ENCRYPTION_KEY`. Keep `.env` private.

4. Start and verify:

```bash
sudo docker compose up -d --build
sudo docker compose ps
curl http://localhost:8080/api/health
```

## Usage

- Dashboard: http://localhost:3000
- n8n: http://localhost:5678
- Import JSON workflows from `workflows/` after reviewing endpoints and timezone.
- Configure only verified public Greenhouse/Lever board identifiers.
- Import LinkedIn/Naukri/Indeed alerts from user-provided details; do not scrape restricted platforms.

## Data safety

`docker compose down` preserves named volumes. `docker compose down -v` deletes them. Do not commit `.env`, personal files or database dumps.

## Version limitations

Does not include the v3.1 chatbot. Binary PDF/DOCX extraction is not included.

See `jobhunter-ai/README.md` and `jobhunter-ai/docs/SETUP.md` for release-specific instructions.
