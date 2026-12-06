#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

CONFIG="./data/homeserver.yaml"

if [ ! -f "$CONFIG" ]; then
  echo "==> Generating Synapse config (server_name=localhost)…"
  docker compose run --rm synapse generate
else
  echo "==> Config already exists, skipping generate."
fi

if ! grep -q "^enable_registration:" "$CONFIG"; then
  echo "==> Enabling open registration for testing…"
  cat >> "$CONFIG" <<'YAML'

enable_registration: true
enable_registration_without_verification: true
YAML
else
  echo "==> Registration already configured, skipping."
fi

if ! grep -q "^rc_login:" "$CONFIG"; then
  echo "==> Relaxing login rate limits for end-to-end tests…"
  cat >> "$CONFIG" <<'YAML'

rc_login:
  address:
    per_second: 10
    burst_count: 100
  account:
    per_second: 10
    burst_count: 100
  failed_attempts:
    per_second: 10
    burst_count: 100
YAML
else
  echo "==> Login rate limits already configured, skipping."
fi

echo "==> Done. Start the server with:  docker compose up -d"
