# JOBHUNTER AI — Installation and Upgrade Guide

## Requirements
Ubuntu 24.04, Docker Engine, Docker Compose plugin and 16 GB RAM recommended. Ollama is CPU-capable; inference is slower without a GPU.

## Install v3.2
```bash
cd ~/Documents/JOBHUNTER-AI/current/v3.2
cp .env.example .env
openssl rand -hex 24
openssl rand -hex 32
nano .env
```
Use the first generated value as `POSTGRES_PASSWORD` and the second as `N8N_ENCRYPTION_KEY`. Keep `COMPOSE_PROJECT_NAME=jobhunter-ai`. Never commit `.env`.

```bash
sudo docker compose up -d --build
sudo docker compose exec ollama ollama pull qwen2.5:3b
sudo docker compose ps
curl http://localhost:8080/api/health
```

Dashboard: http://localhost:3000  
n8n: http://localhost:5678

## Upgrade from v3.1
Back up PostgreSQL first:
```bash
cd ~/Documents/JOBHUNTER-AI/current/v3.1
sudo docker compose exec -T postgres pg_dump -U jobhunter -d jobhunter > ~/Documents/jobhunter-ai-pre-v32.sql
sudo docker compose down
```
Copy `.env` to v3.2 and preserve the compose project name and DB credentials:
```bash
cp .env ../v3.2/.env
cd ../v3.2
grep -q '^COMPOSE_PROJECT_NAME=' .env || echo 'COMPOSE_PROJECT_NAME=jobhunter-ai' >> .env
grep COMPOSE_PROJECT_NAME .env
sudo docker compose up -d --build
sudo docker compose logs --tail=150 backend
curl http://localhost:8080/api/health
```
Flyway runs V3 migration automatically. Do not use `docker compose down -v`; it deletes persistent volumes. Keep v3.1 until verification succeeds.

## Backup
```bash
sudo docker compose exec -T postgres pg_dump -U jobhunter -d jobhunter > ~/Documents/jobhunter-ai-backup.sql
```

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
