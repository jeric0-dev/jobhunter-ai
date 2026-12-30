# JOBHUNTER AI v2.1 — Installation

See `releases/v2.1/README.md` for the complete setup steps.

```bash
cp .env.example .env
# Replace sample secrets in .env.
sudo docker compose up -d --build
sudo docker compose ps
curl http://localhost:8080/api/health
```

Stop without deleting data:

```bash
sudo docker compose down
```

Never use `down -v` unless you intentionally want to delete all persistent volumes.
