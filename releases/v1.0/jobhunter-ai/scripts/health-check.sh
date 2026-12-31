#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
docker compose ps
curl -fsS http://localhost:8080/api/health && echo
curl -fsS http://localhost:8080/api/profile && echo
