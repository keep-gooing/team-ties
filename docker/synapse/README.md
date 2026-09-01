# Local Synapse (Matrix homeserver) — Phase 0

A self-hosted [Synapse](https://github.com/element-hq/synapse) homeserver for local
development of the **corporate-interaction-system** project. The messenger app talks
to this server directly for chats; later phases add the integration service and a
Matrix bot (`@collabbot`) on top of it.

| | |
|---|---|
| Server name | `localhost` |
| Client-Server API | `http://localhost:8008` |
| From Android emulator | `http://10.0.2.2:8008` (already set in the app's `NetworkConfig`) |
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

The app already points at the local homeserver — see
[`app/.../di/AppConfigModule.kt`](../../app/src/main/java/com/oleshchuk/teamties/di/AppConfigModule.kt):

```kotlin
NetworkConfig(
    baseUrl = "http://10.0.2.2:8008/_matrix/client/v3/",
    isDebug = BuildConfig.DEBUG,
)
```

`10.0.2.2` is the special alias the **Android emulator** uses to reach `localhost`
on the host machine. (On a physical device, replace it with your machine's LAN IP.)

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

Use `--admin` for `collabbot` so it can manage rooms in later phases.

---

## Notes

- **Why open registration?** It lets the app's sign-up flow work end-to-end in
  testing. This is a dev-only setting (`enable_registration: true`) appended by
  `setup.sh`; do not use it for any public deployment.
- **`@collabbot`** is created now so later phases (the integration service's Matrix
  bot) can log in as it and post Jira status updates into rooms.
- **`usesCleartextTraffic`** is enabled in the app manifest so plain-HTTP traffic to
  `10.0.2.2:8008` is allowed in development.
