#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

if [ -f "$ROOT/scripts/.env" ]; then
    echo "==> Loading scripts/.env"
    set -a; . "$ROOT/scripts/.env"; set +a
else
    echo "!! scripts/.env not found -- copy scripts/.env.example and fill in Jira vars."
    echo "   Directory/calendar/search will work; 'My Tasks' will return 400."
fi

export MATRIX_BASE_URL="${MATRIX_BASE_URL:-http://localhost:8008}"
export BOT_USER="${BOT_USER:-collabbot}"
export BOT_PASSWORD="${BOT_PASSWORD:-password123}"
export PORT="${PORT:-8080}"

if curl -sf -m 3 "$MATRIX_BASE_URL/_matrix/client/versions" >/dev/null 2>&1; then
    echo "==> Synapse already running on $MATRIX_BASE_URL"
else
    echo "==> Starting Synapse (docker/synapse)"
    docker compose -f "$ROOT/docker/synapse/docker-compose.yml" up -d
    for _ in $(seq 1 30); do
        curl -sf -m 2 "$MATRIX_BASE_URL/_matrix/client/versions" >/dev/null 2>&1 && break
        sleep 2
    done
fi

if curl -sf -m 3 "http://localhost:$PORT/health" >/dev/null 2>&1; then
    echo "==> integration-service already running on :$PORT"
    if [ -n "${JIRA_TOKEN:-}" ] &&
       ! curl -s -m 3 "http://localhost:$PORT/health" | grep -q '"jiraConfigured": *true'; then
        echo
        echo "!! The running service has NO Jira configuration, but scripts/.env sets one."
        echo "   It was started before you filled in the file. Stop it and re-run:"
        echo "     kill \$(lsof -ti :$PORT) && ./scripts/start-backend.sh"
        echo
    fi
else
    echo "==> Starting integration-service on :$PORT (JDK 21)"
    JAVA_HOME="$(/usr/libexec/java_home -v 21)" \
        "$ROOT/integration-service/gradlew" -p "$ROOT/integration-service" run --console=plain &
    for _ in $(seq 1 60); do
        curl -sf -m 2 "http://localhost:$PORT/health" >/dev/null 2>&1 && break
        sleep 2
    done
fi

echo
echo "==> Health:"
curl -s "http://localhost:$PORT/health"
echo
echo "The emulator reaches this host as 10.0.2.2 -- no adb reverse needed."
echo "Press Ctrl+C to stop the integration service (Synapse keeps running in Docker)."
wait
