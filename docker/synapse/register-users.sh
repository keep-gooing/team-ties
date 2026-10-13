#!/usr/bin/env bash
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
register collabbot password123 --no-admin

echo "==> Test accounts ready (password for all: password123)."
