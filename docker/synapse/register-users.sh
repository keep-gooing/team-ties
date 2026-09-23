#!/usr/bin/env bash
# Phase 0 — register the test accounts on the running Synapse homeserver.
#
# Creates 5 users (all password: password123):
#   @alice:localhost     — regular test user
#   @bob:localhost       — second test user (to chat with alice)
#   @carol:localhost     — third test user
#   @david:localhost     — fourth test user
#   @collabbot:localhost — service account used later by the Matrix bot
#
# alice/bob/carol/david mirror the employee directory served by the
# integration service (directory.sample.json), so every person listed there
# can actually be messaged.
#
# Requires the container to be running (docker compose up -d).
# Re-running for an existing user is harmless (Synapse reports it already exists).
#
# Usage:  ./register-users.sh
set -euo pipefail
cd "$(dirname "$0")"

register() {
  local user="$1" pass="$2" admin="$3"
  echo "==> Registering @${user}:localhost (admin=${admin})…"
  docker compose exec -T synapse register_new_matrix_user \
    -u "$user" -p "$pass" "$admin" \
    -c /data/homeserver.yaml http://localhost:8008 || true
}

register alice     password123 --no-admin
register bob       password123 --no-admin
register carol     password123 --no-admin
register david     password123 --no-admin
register collabbot password123 --admin

echo "==> Test accounts ready (password for all: password123)."
