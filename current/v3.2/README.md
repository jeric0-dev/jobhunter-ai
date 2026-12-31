# JOBHUNTER AI v3.2 — Resume-Driven Job Search

JOBHUNTER AI v3.2 upgrades the v3.1 local workspace into a role-agnostic, resume-driven search and application preparation tool.

## What's new

- **Any job role:** search for Backend Engineer, Java Developer, Data Analyst, QA Engineer, Product Manager, DevOps Engineer or another role. The application is no longer hardcoded to Java for search.
- **Resume upload:** PDF, DOCX and TXT text extraction using Apache Tika (8 MB limit). Extracted resume text becomes the selected master resume.
- **Search criteria:** job role, location, minimum/maximum experience and freshness (24 hours, 3, 7, 14, 30, 90 days or any date).
- **Unified job results:** searches the configured public Greenhouse and Lever boards, then filters discovered jobs by criteria.
- **LinkedIn and Naukri destinations:** generates search links with the user's role/location. It does not scrape restricted listings or submit on those platforms.
- **Resume-driven matching:** uses the master resume text, available skill profile and candidate preferences instead of a Java-only fixed skill list.
- **Candidate master data:** save verified name, address, phone, email, notice period, LinkedIn URL and other application facts.
- **Application prefill data:** retrieve the application-specific profile facts, selected master resume and captured questions from one endpoint.
- **Reusable answers:** verified question answers are saved and suggested for future identical questions; recognized facts update master data.
- **Application questions:** manually capture an employer question, pause the application as `PENDING_ANSWERS`, answer it, then move to `PENDING_REVIEW`.
- **Existing features:** job edit/delete/archive, application tracker, n8n workflows and local Ollama chatbot.

## Important source limitations

LinkedIn and Naukri do not expose unrestricted public APIs for third-party job scraping and application submission. v3.2 opens prefilled search destinations for those platforms and supports manual job import. Public Greenhouse and Lever boards are searched only when their identifiers are configured in `.env`.

Employer application forms are not automatically detected by this local release. Add a question in the Questions module when a form requests missing information. Automatic third-party submission is not included; the application prepares information and leaves final review/submission to the user. It does not bypass CAPTCHA, login, anti-bot controls or platform restrictions.

## Requirements

Ubuntu 24.04, Docker Engine, Docker Compose plugin, 16 GB RAM recommended. Ollama runs CPU-only on systems without a GPU; model responses may be slower.

## First installation

```bash
cp .env.example .env
openssl rand -hex 24
openssl rand -hex 32
nano .env
```

Use the first generated value for `POSTGRES_PASSWORD`, the second for `N8N_ENCRYPTION_KEY`. Keep `COMPOSE_PROJECT_NAME=jobhunter-ai`. Never commit `.env`.

```bash
sudo docker compose up -d --build
sudo docker compose exec ollama ollama pull qwen2.5:3b
sudo docker compose ps
curl http://localhost:8080/api/health
```

Open the dashboard at http://localhost:3000 and n8n at http://localhost:5678.

## Upgrade from v3.1

1. Back up PostgreSQL and `.env`.
2. Stop v3.1 with `sudo docker compose down` (do not add `-v`).
3. Copy the existing `.env` into `current/v3.2/`.
4. Verify `COMPOSE_PROJECT_NAME=jobhunter-ai` and existing DB credentials.
5. Run `sudo docker compose up -d --build`.
6. Flyway applies V3 migration automatically. Check `sudo docker compose logs --tail=150 backend`.

Keep the v3.1 directory until you verify your jobs, resumes and application records.

## Documentation

- [Installation and upgrade](../../documentation/INSTALLATION.md)
- [User guide](../../documentation/USER_GUIDE.md)
- [Architecture](../../documentation/ARCHITECTURE.md)
- [API reference](../../documentation/API_REFERENCE.md)
- [GitHub publishing](../../documentation/GITHUB.md)
