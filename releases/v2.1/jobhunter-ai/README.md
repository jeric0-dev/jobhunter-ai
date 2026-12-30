# JOBHUNTER AI

A local-first, assisted job-search and application tracker for a Java backend engineer. It discovers public Greenhouse/Lever listings from configured employer boards, accepts job-alert imports from LinkedIn/Naukri/Indeed, scores roles against a candidate profile, and prepares an application record for human review. It does **not** auto-submit applications or bypass login/CAPTCHA/website restrictions.

## Stack
- Java 21, Spring Boot 3.5, Spring JDBC, Flyway
- PostgreSQL 17
- Ollama (optional local model; matching has a deterministic fallback)
- n8n Community Edition
- React + Vite + Nginx

## Prerequisites
- Ubuntu 24.04, Docker Engine and Docker Compose plugin
- 16 GB RAM recommended; CPU-only inference is slower
- Internet connection for initial image/model downloads

## Quick start

```bash
cd jobhunter-ai
cp .env.example .env
# Change the generated passwords and encryption key before starting.
./scripts/bootstrap.sh
```

Open:
- Dashboard: http://localhost:3000
- API health: http://localhost:8080/api/health
- n8n: http://localhost:5678 (create the first owner account on first visit)
- Ollama API: http://localhost:11434 (local machine only)

The bootstrap script builds the app, starts PostgreSQL/n8n/Ollama, waits for the backend, pulls `qwen2.5:3b`, and prints next steps. Model download is optional for deterministic matching; it is used for AI explanations when available.

## Candidate profile
The Flyway migration seeds only details already available: 3+ years, Java/Spring Boot/Microservices/REST/Kafka/PostgreSQL/MySQL/Maven/Docker/Kubernetes/AWS fundamentals, target 12–18 LPA, 60-day notice, India, onsite/hybrid/remote, product-company preference. Edit the profile through `PUT /api/profile` or the SQL migration before first run. Do not put secrets in the profile.

## Configure public ATS boards
Set comma-separated board identifiers in `.env`:

```dotenv
GREENHOUSE_BOARDS=company_board_token,another_board_token
LEVER_SITES=company-slug,another-company
```

Greenhouse board token is the public board identifier used in `https://boards.greenhouse.io/{token}`. Lever slug is the company slug used in `https://jobs.lever.co/{slug}`. The adapters fetch public listings only. They do not discover every company automatically. Find target product companies and add their board identifiers.

## LinkedIn, Naukri and Indeed
Use the portals' own saved searches/job alerts and import the alert's job URL/details using the dashboard's **Add job** form or `POST /api/jobs/import`. The local app does not scrape authenticated pages or automate prohibited interactions. Review and submit applications yourself.

## n8n workflows
Import `workflows/daily-discovery-and-matching.json` in n8n. It runs daily at 07:00 Asia/Kolkata and calls the backend discovery and matching endpoints. Configure the board lists in `.env` and restart if changed. The second workflow is an optional 22:00 daily summary trigger; it calls `/api/reports/daily`.

## API examples

```bash
curl http://localhost:8080/api/jobs
curl -X POST http://localhost:8080/api/jobs/discover
curl -X POST http://localhost:8080/api/matching/run
curl -X POST http://localhost:8080/api/jobs/import \
  -H 'Content-Type: application/json' \
  -d '{"source":"NAUKRI","title":"Java Backend Developer","company":"Example Co","location":"Bengaluru / Hybrid","url":"https://example.com/job/123","description":"Java, Spring Boot, Kafka, PostgreSQL; 3+ years","salary":"12-18 LPA"}'
```

## Status flow
`DISCOVERED -> MATCHED -> SHORTLISTED -> READY_TO_APPLY -> APPLIED -> INTERVIEW / REJECTED / OFFER`

`POST /api/applications/{jobId}/prepare` creates a `READY_TO_APPLY` record. `PATCH /api/applications/{id}/status` records a status after the user submits the application or receives an update.

## Useful commands

```bash
docker compose ps
docker compose logs -f backend
docker compose logs -f n8n
docker compose exec ollama ollama list
docker compose down                 # preserve named volumes
docker compose down -v              # destructive: deletes DB, n8n and model data
```

## Security and limitations
- All published service ports bind to `127.0.0.1`; this is a local development deployment.
- Change `.env` credentials. Do not expose this stack directly to the public internet.
- LinkedIn/Naukri/Indeed access is via user-provided alerts/imports; no credential scraping or auto-submit bot.
- No guarantee of 10–20 new qualifying jobs every day. Job supply depends on employer boards and market conditions.
- Ollama model quality and speed depend on hardware. With 16 GB RAM and no GPU, start with the 3B model.
- Resume tailoring is not included as an automated PDF rewrite yet. This version provides matching and application tracking without inventing candidate achievements.


## v2.1 additions (this update)

This update is additive: Flyway `V2__job_management_questions_resumes.sql` extends the existing schema without dropping existing records.

### Job management API
- `PUT /api/jobs/{jobId}` — edit title, company, location, workMode, url, description, salary, experience.
- `DELETE /api/jobs/{jobId}` — soft-delete a discovered job. Application history remains in the database.
- `POST /api/jobs/bulk-delete` — body `{"ids":["<uuid>"]}`; soft-delete selected jobs.
- `DELETE /api/jobs` — soft-delete all active discovered jobs.
- `POST /api/jobs/{jobId}/archive` — archive without deleting.

### Questions API
- `GET /api/questions` or `GET /api/questions?status=PENDING`
- `POST /api/applications/{applicationId}/questions` — add a captured question. Body: `{"question":"...","type":"TEXT","required":true,"suggestedAnswer":"..."}`.
- `PUT /api/questions/{questionId}` — save an answer. Body: `{"answer":"..."}`. When all required pending questions have answers, application status moves to `PENDING_REVIEW`.
- `POST /api/questions/{questionId}/review` — mark a saved answer reviewed.

### Resume API
- `GET /api/resumes`
- `POST /api/resumes` — create a version with `name`, optional `fileName`, `contentText`, and `isMaster`.
- `GET /api/resumes/{resumeId}`
- `PUT /api/resumes/{resumeId}`
- `DELETE /api/resumes/{resumeId}`

The resume editor currently stores extracted/plain-text resume content and file metadata. Binary PDF/DOCX upload, extraction, tailoring and export are a subsequent implementation phase. Likewise, this release adds the question queue and application statuses but does not yet automatically inspect or submit third-party application forms. Do not mark an application as submitted until the employer confirms successful submission.
