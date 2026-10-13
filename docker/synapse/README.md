# Local Synapse (Matrix homeserver)

A self-hosted [Synapse](https://github.com/element-hq/synapse) homeserver for local
development of the **corporate-interaction-system** project. The messenger app talks
to this server directly for chats; later phases add the integration service and a
Matrix bot (`@collabbot`) on top of it.

| | |
|---|---|
| Server name | `localhost` |
| Client-Server API | `http://localhost:8008` |
| From Android emulator | `http://10.0.2.2:8008` (default `MATRIX_BASE_URL`, see the root README) |
| Test users | `@alice`, `@bob`, `@collabbot` — password `password123` |

> **Prerequisites:** Docker Desktop (Docker 24+ with Compose v2).
> The `data/` folder (generated config, signing keys, database) is git-ignored —
> no secrets are committed.

---

## Quick start

All commands are run from this directory (`docker/synapse`):

```bash
cd docker/synapse

# 1. Generate config + signing keys and enable test registration (run once).
./setup.sh

# 2. Start the homeserver in the background.
docker compose up -d

# 3. Create the 3 test accounts (alice, bob, collabbot).
./register-users.sh

# 4. Verify it's up.
curl http://localhost:8008/_matrix/client/versions
```

A successful step 4 returns a JSON list of supported Matrix versions.

### Stopping / resetting

```bash
docker compose down          # stop the server (keeps data)
docker compose logs -f       # follow server logs
rm -rf data/                 # full reset (deletes config, keys, users, messages)
```

---

## Running the Android app against this server

The app points at the local homeserver by default: `MATRIX_BASE_URL` in `BuildConfig`
is `http://10.0.2.2:8008/_matrix/client/v3/` unless `local.properties` overrides it
(see "Server addresses" in the root [README](../../README.md)).

`10.0.2.2` is the special alias the **Android emulator** uses to reach `localhost`
on the host machine. On a physical device, set the addresses in `local.properties`
to your machine's LAN IP.

1. Start Synapse (steps above) and an Android emulator.
2. Build & install the app:
   ```bash
   # from the repo root; JDK 21 is required (AGP 8.13 / Gradle 8.14)
   JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :app:installDebug
   ```
   Or just press **Run** in Android Studio (it uses the bundled JBR 21).
3. In the app, sign in with `alice` / `password123` (or sign up a new user — open
   registration is enabled).
4. Start a chat with `@bob:localhost` and send a message.

---

## Manual account registration (alternative to the script)

```bash
docker compose exec synapse register_new_matrix_user \
  -u alice -p password123 --no-admin \
  -c /data/homeserver.yaml http://localhost:8008
```

`collabbot` is registered with `--no-admin` as well: the bot only uses the
Client-Server API (`/_matrix/client/...`) as a regular room member and never calls the
Synapse Admin API (`/_synapse/admin`).

### Re-registering the bot in an existing environment

Earlier versions of `register-users.sh` created `collabbot` with `--admin`. Re-running
the script does not change an existing account (`register_new_matrix_user` reports
that the user ID is taken), so a bot created before stays an admin until the
database is reset or the flag is cleared.

Option A — full reset (removes all users, rooms and messages):

```bash
docker compose down
rm -rf data/
./setup.sh
docker compose up -d
./register-users.sh
```

Option B — keep the data and clear the admin flag in the SQLite database:

```bash
docker compose stop synapse
docker compose run --rm --no-deps --entrypoint python synapse -c \
  "import sqlite3; c = sqlite3.connect('/data/homeserver.db'); c.execute(\"UPDATE users SET admin = 0 WHERE name = '@collabbot:localhost'\"); c.commit()"
docker compose start synapse
```

Check the result (prints `0`):

```bash
docker compose run --rm --no-deps --entrypoint python synapse -c \
  "import sqlite3; print(sqlite3.connect('/data/homeserver.db').execute(\"SELECT admin FROM users WHERE name = '@collabbot:localhost'\").fetchone()[0])"
```

After either option restart the integration service so the bot logs in again.

---

## Notes

- **Why open registration?** It lets the app's sign-up flow work end-to-end in
  testing. This is a dev-only setting (`enable_registration: true`) appended by
  `setup.sh`; do not use it for any public deployment.
- **`@collabbot`** is created now so later phases (the integration service's Matrix
  bot) can log in as it and post Jira status updates into rooms.
- **`usesCleartextTraffic`** is enabled in the app manifest so plain-HTTP traffic to
  `10.0.2.2:8008` is allowed in development.
