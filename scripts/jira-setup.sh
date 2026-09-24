#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

if [ ! -f "$ROOT/scripts/.env" ]; then
    echo "!! scripts/.env not found -- copy scripts/.env.example and fill in the Jira vars."
    exit 2
fi
set -a; . "$ROOT/scripts/.env"; set +a

JAVA_HOME="$(/usr/libexec/java_home -v 21)" \
    "$ROOT/integration-service/gradlew" -p "$ROOT/integration-service" -q runJiraSetup
