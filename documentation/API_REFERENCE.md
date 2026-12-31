# JOBHUNTER AI — API Reference (v3.2)

Base URL: `http://localhost:8080/api`

| Method | Path | Purpose |
|---|---|---|
| GET | `/health` | Health |
| GET / PUT | `/profile` | Candidate profile |
| GET | `/jobs` | List active jobs |
| POST | `/jobs/search` | Search criteria: role, location, minExperience, maxExperience, freshnessDays |
| POST | `/jobs/discover` | Discover configured public Greenhouse/Lever boards |
| POST | `/jobs/import` | Import a job |
| PUT / DELETE | `/jobs/{jobId}` | Edit or soft-delete |
| POST | `/matching/run` | Resume/profile-driven matching |
| POST | `/applications/{jobId}/prepare` | Prepare application |
| GET | `/applications` | List applications |
| PATCH | `/applications/{id}/status` | Update status |
| GET | `/applications/{id}/prefill` | Return application, master data, master resume metadata and captured questions |
| GET | `/questions` | List employer questions |
| POST | `/applications/{applicationId}/questions` | Capture a question |
| PUT | `/questions/{questionId}` | Save answer; store verified answer memory |
| POST | `/questions/{questionId}/review` | Mark reviewed |
| GET / POST | `/resumes` | List/create text resume versions |
| POST multipart | `/resumes/upload` | Upload PDF/DOCX/TXT; fields `file`, `master`, `name` |
| GET / PUT / DELETE | `/resumes/{resumeId}` | Manage resume version |
| GET / PUT | `/master-data` | Read/save verified candidate master data |
| DELETE | `/master-data/{key}` | Delete master-data item |
| POST | `/assistant/chat` | Local Ollama chatbot |

## Job search example
```json
{
  "role": "Backend Engineer",
  "location": "Bengaluru",
  "minExperience": 3,
  "maxExperience": 5,
  "freshnessDays": 7
}
```

The response contains `count`, `jobs`, `criteria`, `discovery`, `externalSearches` (LinkedIn and Naukri URLs) and a platform limitation notice.

## Master data example
```json
{
  "key": "address",
  "label": "Current address",
  "value": "Your verified address"
}
```

Only enter your real information. Do not commit application answers or personal data to Git.
