# Setup notes

## Install Docker on Ubuntu 24.04
Use Docker's official Ubuntu installation instructions: https://docs.docker.com/engine/install/ubuntu/ . Install the Docker Compose plugin and verify `docker compose version`. Add your user to the docker group only if you understand that docker-group membership grants root-equivalent host privileges; otherwise use `sudo docker` and adjust the script accordingly.

## First run
1. `cp .env.example .env`
2. Generate secrets: `openssl rand -hex 24` for `POSTGRES_PASSWORD`, and `openssl rand -hex 32` for `N8N_ENCRYPTION_KEY`.
3. Edit `.env`; set both secrets and optionally `GREENHOUSE_BOARDS` / `LEVER_SITES`.
4. `./scripts/bootstrap.sh`
5. Open the dashboard and n8n. In n8n, import both JSON workflows from `workflows/`, activate them, and confirm timezone Asia/Kolkata.

## Board discovery
The Greenhouse adapter uses each board's public `jobs?content=true` endpoint. Lever uses its public postings endpoint. The project only fetches board identifiers you explicitly configure. Do not guess board slugs: confirm the employer's public career page first.

## Profile updates
`PUT /api/profile` accepts JSON fields: `fullName`, `email`, `phone`, `currentTitle`, `experienceYears`, `expectedCtcMinLpa`, `expectedCtcMaxLpa`, `noticePeriodDays`, `preferredLocations`, `preferredWorkModes`, `preferredCompanyTypes`. The seed deliberately leaves identity/contact details blank.

## Troubleshooting
- `docker compose logs -f backend`: Spring/Flyway startup errors.
- If PostgreSQL init script changes after first startup, the script will not rerun against an existing volume. To reset a brand-new local install only: `docker compose down -v` then start again. This deletes all stored jobs and application data.
- Model download can take time. Matching works without it; the baseline matcher is deterministic.
- If the backend cannot connect to Ollama, confirm service is running. Current matching uses deterministic scoring and does not require model inference.
