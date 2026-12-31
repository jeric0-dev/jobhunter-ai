# Publish JOBHUNTER AI to GitHub

## 1. Initialize Git locally

```bash
cd ~/Documents/JOBHUNTER-AI
git init
git branch -M main
git status
```

## 2. Check for secrets and personal files

```bash
git status --short
find . -name .env -o -name '*.sql' -o -name '*.dump'
```

Commit `.env.example` only. Never commit `.env`, database dumps, resume files, passwords, tokens or n8n credentials. If a secret was committed earlier, rotate it; deleting it later does not remove it from Git history.

## 3. Commit the project

```bash
git add .
git status
git commit -m "Initial JOBHUNTER AI release repository"
```

If Git needs identity:

```bash
git config --global user.name "Your GitHub Name"
git config --global user.email "your-verified-github-email"
```

## 4. Create the GitHub repository

1. Sign in at https://github.com/
2. Choose **New repository**.
3. Name it `jobhunter-ai`.
4. Choose **Private** initially.
5. Do not initialize with README or .gitignore; these already exist locally.
6. Create the repository.

## 5. Connect and push

Replace the username placeholder:

```bash
git remote add origin https://github.com/YOUR_GITHUB_USERNAME/jobhunter-ai.git
git remote -v
git push -u origin main
```

Authenticate through Git Credential Manager/browser or a GitHub Personal Access Token. Never paste a token into chat or commit it.

## 6. Tag v3.1

```bash
git tag -a v3.1.0 -m "JOBHUNTER AI v3.1"
git push origin v3.1.0
```

## 7. Future feature workflow

```bash
git switch -c feature/chat-history
# edit and test
git add .
git commit -m "Add persistent chatbot conversation history"
git push -u origin feature/chat-history
```

Open a Pull Request, review the diff, then merge to `main`.

## Repository hygiene
Keep `main` stable. Tag releases (`v1.0.0`, `v2.1.0`, `v3.1.0`). Keep historical code under `releases/` and active work under `current/`. Never store `.env`, personal resumes or database dumps in Git.


## v3.2 release tag

```bash
git add .
git commit -m "Release JOBHUNTER AI v3.2 resume-driven search"
git tag -a v3.2.0 -m "JOBHUNTER AI v3.2"
git push origin main
git push origin v3.2.0
```
