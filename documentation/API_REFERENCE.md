# JOBHUNTER AI — API Reference (v3.1)

Base URL: `http://localhost:8080/api`

| Method | Path | Purpose |
|---|---|---|
| GET | `/health` | Backend health |
| GET / PUT | `/profile` | Read/update candidate profile |
| GET | `/jobs` | List active jobs |
| POST | `/jobs/import` | Import a job |
| PUT / DELETE | `/jobs/{jobId}` | Edit or soft-delete a job |
| POST | `/jobs/bulk-delete` | Soft-delete selected jobs |
| DELETE | `/jobs` | Soft-delete all active jobs |
| POST | `/jobs/{jobId}/archive` | Archive a job |
| POST | `/jobs/discover` | Discover configured public ATS boards |
| POST | `/matching/run` | Run baseline matching |
| POST | `/jobs/{jobId}/explain` | Local AI job assessment |
| POST | `/applications/{jobId}/prepare` | Prepare application record |
| GET | `/applications` | List applications |
| PATCH | `/applications/{id}/status` | Update application status |
| GET | `/questions` | List employer questions |
| POST | `/applications/{applicationId}/questions` | Add an employer question |
| PUT | `/questions/{questionId}` | Save an answer |
| POST | `/questions/{questionId}/review` | Mark answered question reviewed |
| GET / POST | `/resumes` | List/create resume versions |
| GET / PUT / DELETE | `/resumes/{resumeId}` | Read/update/delete resume version |
| GET | `/reports/daily` | Daily counters |
| POST | `/assistant/chat` | Local Ollama chatbot |

## Chat request

```json
{
  "messages": [
    {"role": "user", "content": "Explain Kafka consumer groups with a Java example."}
  ]
}
```

Response shape:

```json
{"model":"qwen2.5:3b","reply":"..."}
```

## Job import example

```json
{
  "source": "MANUAL",
  "externalId": "company-role-001",
  "title": "Java Backend Developer",
  "company": "Example Company",
  "location": "India",
  "workMode": "HYBRID",
  "url": "https://example.com/careers/job-001",
  "description": "Spring Boot, Java, PostgreSQL and Kafka",
  "salary": "₹12–18 LPA",
  "experience": "3+ years"
}
```

Use your real profile details; do not copy placeholder identity values.
