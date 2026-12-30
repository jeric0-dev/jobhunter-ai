# JOBHUNTER AI — Release Repository

A local-first job discovery, matching, career assistance and application management workspace.

## Releases

| Release | Location | Purpose |
|---|---|---|
| v1.0 | `releases/v1.0/jobhunter-ai/` | Initial job discovery, deterministic matching, application preparation and n8n workflows |
| v2.1 | `releases/v2.1/jobhunter-ai/` | Job management, question queue, resume-version metadata and application tracker |
| v3.1 | `current/v3.1/` | Active release; adds the local Ollama-powered AI Chatbot |

**Use `current/v3.1` for new development.** Historical releases are retained for reference. Do not run multiple releases against the same database volume simultaneously.

## Quick start — Ubuntu 24.04

```bash
cd current/v3.1
cp .env.example .env
openssl rand -hex 24
openssl rand -hex 32
nano .env
sudo docker compose up -d --build
sudo docker compose exec ollama ollama pull qwen2.5:3b
```

Set the generated secrets in `.env` before starting. Keep `.env` private and do not commit it.

Open the dashboard at http://localhost:3000 and n8n at http://localhost:5678.

## Documentation

- [Installation and upgrade](documentation/INSTALLATION.md)
- [User guide](documentation/USER_GUIDE.md)
- [Architecture](documentation/ARCHITECTURE.md)
- [API reference](documentation/API_REFERENCE.md)
- [GitHub repository setup](documentation/GITHUB.md)
- [Roadmap and release scope](documentation/ROADMAP.md)

## Technology

Java 21 / Spring Boot 3.5 / PostgreSQL 17 / Flyway / React / Vite / Nginx / Ollama / n8n / Docker Compose.

## Safety and boundaries

The chatbot uses a local Ollama model. AI output can be wrong and must be reviewed. Do not enter passwords, OTPs, API keys or sensitive information. Application submission remains human-approved. The project does not bypass CAPTCHA, authentication, access controls or job-platform restrictions. Public Greenhouse and Lever listings are queried only for board identifiers configured by the user; LinkedIn, Naukri and Indeed jobs can be added through user-provided alerts/details.

## Project layout

```text
JOBHUNTER-AI/
├── README.md
├── .gitignore
├── .gitattributes
├── documentation/
├── releases/
│   ├── v1.0/jobhunter-ai/
│   └── v2.1/jobhunter-ai/
└── current/
    └── v3.1/
        ├── backend/
        ├── frontend/
        ├── postgres/
        ├── scripts/
        ├── workflows/
        └── docker-compose.yml
```
