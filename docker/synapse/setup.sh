#!/usr/bin/env bash
# Phase 0 — prepare the local Synapse homeserver.
#
# 1. Generates homeserver.yaml + signing keys on first run (idempotent).
# 2. Enables open registration so the messenger sign-up flow works in tests.
#
# Usage:  ./setup.sh
set -euo pipefail
cd "$(dirname "$0")"

CONFIG="./data/homeserver.yaml"

if [ ! -f "$CONFIG" ]; then
  echo "==> Generating Synapse config (server_name=localhost)…"
  docker compose run --rm synapse generate
else
  echo "==> Config already exists, skipping generate."
fi

# Enable registration for testing (idempotent — only append once).
if ! grep -q "^enable_registration:" "$CONFIG"; then
  echo "==> Enabling open registration for testing…"
  cat >> "$CONFIG" <<'YAML'

# --- Added by docker/synapse/setup.sh (Phase 0, test only) ---
enable_registration: true
enable_registration_without_verification: true
YAML
else
  echo "==> Registration already configured, skipping."
fi

echo "==> Done. Start the server with:  docker compose up -d"
