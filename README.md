# JOBHUNTER AI — Release Repository

Local-first job discovery, resume-driven matching, application preparation and career assistance.

| Release | Directory | Scope |
|---|---|---|
| v1.0 | `releases/v1.0/jobhunter-ai/` | Initial job discovery and matching |
| v2.1 | `releases/v2.1/jobhunter-ai/` | Job management, questions and resume metadata |
| v3.1 | `current/v3.1/` | Local Ollama career chatbot |
| **v3.2** | **`current/v3.2/`** | **Resume-driven multi-role search, resume upload, candidate master data and reusable application answers** |

Use `current/v3.2` for active development. Historical versions are retained for reference.

## Quick start — Ubuntu 24.04

```bash
cd current/v3.2
cp .env.example .env
openssl rand -hex 24
openssl rand -hex 32
nano .env
sudo docker compose up -d --build
sudo docker compose exec ollama ollama pull qwen2.5:3b
```

Open http://localhost:3000.

## Documentation

- [Installation and upgrade](documentation/INSTALLATION.md)
- [User guide](documentation/USER_GUIDE.md)
- [Architecture](documentation/ARCHITECTURE.md)
- [API reference](documentation/API_REFERENCE.md)
- [GitHub publishing](documentation/GITHUB.md)
- [Roadmap](documentation/ROADMAP.md)

## Platform boundaries

Public Greenhouse and Lever boards are queried only when configured. LinkedIn and Naukri search links are generated for the requested role and location; restricted listings are not scraped. Application forms are not automatically detected in this release and final submission remains user-reviewed. Never bypass CAPTCHA, login or anti-bot controls.

Do not commit `.env`, resumes, database dumps or personal application answers.
