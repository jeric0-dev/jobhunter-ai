# JOBHUNTER AI — User Guide (v3.2)

## 1. Upload your resume
Open **Resume Manager** and upload PDF, DOCX or TXT (maximum 8 MB). Apache Tika extracts selectable text and saves the upload as a resume version. The selected master resume is used for matching and AI job assessment. Scanned PDFs without embedded text need OCR, which is not included. Review extracted contact details in Master Data; resume extraction is not guaranteed to be correct.

## 2. Search jobs
Open **Search Jobs** and enter:
- Job role (any role; no Java-only restriction)
- Location
- Minimum and maximum experience
- Job freshness

Click **Search jobs**. The application discovers configured public Greenhouse and Lever boards and filters available stored jobs by your criteria. The page also creates LinkedIn and Naukri search links using the role/location you entered. Those platform results open on their own websites; they are not scraped into the dashboard by v3.2.

A freshness filter uses the posting date when a source supplies it, otherwise the local discovery timestamp. This fallback can make older postings appear recent after first import; verify the employer's original posting date.

## 3. Match and prepare
Run matching to score jobs against master resume text, candidate skills and profile preferences. Scores are a ranking aid, not a hiring prediction. Review the employer description, location, experience and compensation before preparing an application.

## 4. Questions and answer reuse
In Applications, prepare an application. When an employer form asks for a missing fact, open Questions, select the application and capture the question. The application changes to `PENDING_ANSWERS`.

Answer truthfully. Answers are stored in the verified answer history. Recognized answers such as address, email, phone, name, LinkedIn URL and notice period are also added to Candidate Master Data. When the same or a recognized question appears later, the app can suggest the saved answer. Confirm it is still correct before reuse. When required questions are answered, the application moves to `PENDING_REVIEW`.

v3.2 does not automatically inspect a live employer form or detect questions in the browser. Capture the question in the Questions screen.

## 5. Candidate Master Data
Store reusable facts such as:
- Full name
- Email and phone
- Address
- LinkedIn URL
- Current title and experience
- Notice period
- Other employer-specific facts

Edit or delete stale values. Values extracted from a resume are marked unverified until reviewed or saved as user-verified.

## 6. Application submission
v3.2 prepares candidate information and tracks application state. Final review and submission remain user-controlled. Do not use this application to bypass CAPTCHA, authentication, anti-bot controls or platform restrictions. LinkedIn and Naukri are opened as external search destinations.

## 7. AI chatbot
The local Ollama assistant can help with job descriptions, interview preparation, resume wording and career questions. AI responses can be wrong; verify all factual claims.

## Troubleshooting
```bash
sudo docker compose ps
sudo docker compose logs --tail=150 backend
sudo docker compose logs --tail=100 frontend
sudo docker compose logs --tail=100 ollama
sudo docker compose exec ollama ollama list
```
