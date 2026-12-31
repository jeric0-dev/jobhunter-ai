#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if ! command -v docker >/dev/null 2>&1; then echo "Docker is required. Install Docker Engine and Compose plugin first."; exit 1; fi
if ! docker compose version >/dev/null 2>&1; then echo "Docker Compose plugin is required."; exit 1; fi
if [ ! -f .env ]; then cp .env.example .env; echo "Created .env. Edit passwords and N8N_ENCRYPTION_KEY, then rerun."; exit 1; fi
if grep -Eq 'replace_with_' .env; then echo "Please replace placeholder credentials in .env before continuing."; exit 1; fi
docker compose up -d --build
printf 'Waiting for backend'
for i in $(seq 1 90); do
  if curl -fsS http://127.0.0.1:8080/api/health >/dev/null; then echo; break; fi
  printf '.'; sleep 3
  if [ "$i" -eq 90 ]; then echo; docker compose logs backend; exit 1; fi
done
MODEL=$(grep '^OLLAMA_MODEL=' .env | cut -d= -f2-)
MODEL=${MODEL:-qwen2.5:3b}
echo "Pulling local model ${MODEL} (this may take several minutes)..."
docker compose exec -T ollama ollama pull "$MODEL"
echo
echo "JOBHUNTER AI is running: http://localhost:3000"
echo "n8n: http://localhost:5678 (create the owner account on first visit)"
echo "API: http://localhost:8080/api/health"
echo "Next: configure GREENHOUSE_BOARDS and LEVER_SITES in .env, then restart with docker compose up -d."
