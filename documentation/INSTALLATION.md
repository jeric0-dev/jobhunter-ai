# JOBHUNTER AI — Installation and Upgrade Guide

This guide covers active v3.1 on Ubuntu 24.04. Historical releases are in `releases/`. Run only one release against a given database volume at a time.

## Requirements

- Ubuntu 24.04 (or compatible Linux)
- Docker Engine and Docker Compose plugin
- 16 GB RAM recommended; CPU-only Ollama works but inference can be slower
- Internet access for initial container/model downloads

Verify:

```bash
docker --version
docker compose version
```

Install Docker using https://docs.docker.com/engine/install/ubuntu/

## First-time installation

```bash
cd ~/Documents/JOBHUNTER-AI/current/v3.1
cp .env.example .env
openssl rand -hex 24
openssl rand -hex 32
nano .env
```

Set the first generated value as `POSTGRES_PASSWORD` and the second as `N8N_ENCRYPTION_KEY`. Keep `COMPOSE_PROJECT_NAME=jobhunter-ai`. Never commit `.env`.

```bash
sudo docker compose up -d --build
sudo docker compose exec ollama ollama pull qwen2.5:3b
sudo docker compose ps
curl http://localhost:8080/api/health
```

Open dashboard `http://localhost:3000`, n8n `http://localhost:5678`, backend health `http://localhost:8080/api/health`.

## Upgrade from v2.1 without losing data

1. Stop old containers without removing volumes:

```bash
cd ~/Documents/jobhunter-ai-backup
sudo docker compose down
```

2. Copy the old environment file into v3.1:

```bash
cp ~/Documents/jobhunter-ai-backup/.env ~/Documents/JOBHUNTER-AI/current/v3.1/.env
```

3. Verify `COMPOSE_PROJECT_NAME=jobhunter-ai` and preserve the old PostgreSQL credentials/database name.
4. Start v3.1:

```bash
cd ~/Documents/JOBHUNTER-AI/current/v3.1
sudo docker compose up -d --build
sudo docker compose ps
sudo docker compose logs --tail=100 backend
curl http://localhost:8080/api/health
```

Keep the backup directory until you verify jobs and applications. Do not run `docker compose down -v` during an upgrade.

## Backup and restore

```bash
sudo docker compose exec -T postgres pg_dump -U jobhunter -d jobhunter > ~/Documents/jobhunter-ai-backup.sql
```

Restore only to the intended database:

```bash
cat ~/Documents/jobhunter-ai-backup.sql | sudo docker compose exec -T postgres psql -U jobhunter -d jobhunter
```

Never commit database dumps, resumes, credentials or personal data.

## Operations

```bash
sudo docker compose ps
sudo docker compose logs --tail=100 backend
sudo docker compose logs --tail=100 frontend
sudo docker compose logs --tail=100 ollama
sudo docker compose stop
sudo docker compose start
sudo docker compose down
```

`down` preserves named volumes. `down -v` deletes persistent data.
