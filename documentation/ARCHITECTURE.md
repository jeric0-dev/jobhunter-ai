# JOBHUNTER AI — Architecture (v3.2)

```text
Browser
  -> React + Vite assets served by Nginx :3000
  -> Spring Boot REST API :8080
       -> PostgreSQL 17 + Flyway
            jobs, applications, questions, resume_versions,
            candidate_master_data, application_answer_memory
       -> Ollama :11434
n8n :5678 -> scheduled HTTP workflows -> Spring Boot
```

## Resume-driven matching
The master resume text is extracted from PDF/DOCX/TXT using Apache Tika. MatchingService uses the master resume's recognized skill terms, candidate_skills and profile values. This is a deterministic baseline matcher, not an LLM hiring decision.

## Search
`POST /api/jobs/search` triggers configured public Greenhouse/Lever discovery, filters the stored job set by role, location, experience and freshness, and returns generated LinkedIn/Naukri search URLs. It does not crawl or scrape restricted platform pages. Posting-date freshness falls back to discovery time when source posting date is absent.

## Answer memory
Candidate master data stores explicit reusable facts. Application answer memory stores verified question/answer pairs. Question creation looks up recognized master-data keys or an exact normalized prior question. Answering a recognized question can update the relevant master-data key. Users must review suggestions before using them.

## Resume upload
`POST /api/resumes/upload` accepts PDF, DOCX or TXT up to 8 MB, extracts text and stores it in `resume_versions`. Email and phone pattern matches are stored as unverified extracted master data for user review. OCR for image-only PDFs is not included.

## Application boundary
This release captures questions manually and prepares application data. It does not detect third-party browser forms or auto-submit LinkedIn/Naukri applications. Browser automation must respect each platform's terms, user authentication, CAPTCHA and anti-bot controls.
