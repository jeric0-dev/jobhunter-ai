# JOBHUNTER AI — User Guide

## Candidate profile
The starter profile is configured for a Java Backend Developer search: 3+ years, ₹12–18 LPA target, 60-day notice period, India, product companies, and remote/hybrid/onsite preferences. Verify all profile details before relying on matching.

## Overview
Shows discovered jobs, shortlisted roles, prepared applications and pending questions.

## Job Discovery
- Discover jobs queries only public Greenhouse and Lever boards whose identifiers you configure.
- Add job imports a user-provided alert or URL.
- Edit updates stored details.
- Delete, Delete selected and Clear all soft-delete jobs.
- Archive hides a job without deleting it.
- Search filters by title, company, location and source.

Deleting a discovered job is designed to preserve application history. This is not a universal search engine: configure verified public ATS board slugs or import jobs from alerts.

## Matching and AI review
The baseline match score is deterministic and is a sorting aid, not a guarantee. Local Ollama job assessments may be inaccurate. Verify salary, seniority, location and skills against the employer's original listing.

## Applications
Prepare an application record from a job. Track statuses such as `READY_TO_APPLY`, `PENDING_ANSWERS`, `PENDING_REVIEW`, `APPLIED`, `INTERVIEW`, `REJECTED`, `OFFER`, `WITHDRAWN` and `FAILED`. Only mark a job as applied after the employer confirms submission.

## Questions
Employer questions can be recorded against an application. Save truthful answers and review them. Required unanswered questions should keep the application in `PENDING_ANSWERS`. Automatic browser detection of live employer forms is not included in v3.1.

## Resume Manager
Create named resume versions and paste extracted text. Mark one as master. This release stores text and file-name metadata; binary PDF/DOCX upload and parsing are not included. Never let AI invent employers, dates, achievements, metrics or qualifications.

## AI Chatbot
Select **AI Chatbot** in the left navigation. Ask about Java/backend topics, interview preparation, resume wording, salary negotiation or how to use JOBHUNTER. The last 12 messages are sent to local Ollama. Chat history is currently kept in browser component state, not persisted in PostgreSQL.

The chatbot is not an internet-connected ChatGPT replacement and does not browse live websites. Do not enter passwords, OTPs, API keys or other secrets. Verify important answers.

## n8n
Import the JSON workflows under `current/v3.1/workflows/`. Review node URLs, set timezone to `Asia/Kolkata`, test manually, then activate.

## Troubleshooting
```bash
sudo docker compose ps
sudo docker compose logs --tail=100 backend
sudo docker compose logs --tail=100 frontend
sudo docker compose logs --tail=100 ollama
sudo docker compose exec ollama ollama list
sudo docker compose exec ollama ollama pull qwen2.5:3b
```
