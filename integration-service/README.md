# Integration Service (Phase 1)

Ktor (Kotlin) backend that sits between the Android messenger and corporate
services. **Phase 1** delivers the skeleton: a health endpoint, read-only Jira
task fetching (`GET /api/tasks`), and a Matrix bot that can log in (`@collabbot`).
Two-way Jira actions and bot publishing arrive in later phases.

It is a **separate Gradle build** (`integration-service/`), independent of the
Android app build.

## Configuration (environment variables only)

No secrets in code — everything comes from the environment:

| Variable | Required for | Example |
|---|---|---|
| `PORT` | server | `8080` (default) |
| `JIRA_BASE_URL` | `/api/tasks` | `https://your-org.atlassian.net` |
| `JIRA_EMAIL` | `/api/tasks` | `you@your-org.com` |
| `JIRA_TOKEN` | `/api/tasks` | Jira Cloud API token ([create one](https://id.atlassian.com/manage-profile/security/api-tokens)) |
| `MATRIX_BASE_URL` | bot | `http://localhost:8008` (default) |
| `BOT_USER` | bot | `collabbot` |
| `BOT_PASSWORD` | bot | `password123` |

`/health` works without any configuration; `/api/tasks` requires the Jira vars;
the bot logs in at startup only when the Matrix vars are set.

## Run locally

From `integration-service/` (JDK 21 required):

```bash
export JIRA_BASE_URL="https://your-org.atlassian.net"
export JIRA_EMAIL="you@your-org.com"
export JIRA_TOKEN="••••••"
export MATRIX_BASE_URL="http://localhost:8008"   # local Synapse from Phase 0
export BOT_USER="collabbot"
export BOT_PASSWORD="password123"

JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew run
```

### Verify the Matrix bot login on its own

Requires the Phase 0 Synapse to be running (`docker/synapse`):

```bash
MATRIX_BASE_URL=http://localhost:8008 BOT_USER=collabbot BOT_PASSWORD=password123 \
  JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew -q runBotLoginCheck
# -> Bot login OK: @collabbot:localhost
```

### Run the unit tests

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew test
```

## API

### `GET /health`

```bash
curl http://localhost:8080/health
```
```json
{ "status": "ok", "jiraConfigured": true, "matrixConfigured": true }
```

### `GET /api/tasks?assignee=me`

Returns the issues assigned to the authenticated Jira user
(`JQL: assignee = currentUser() ORDER BY updated DESC`).

```bash
curl "http://localhost:8080/api/tasks?assignee=me"
```
```json
[
  {
    "id": "10001",
    "key": "PROJ-1",
    "title": "Fix login bug",
    "status": "In Progress",
    "assignee": "Olha O",
    "url": "https://your-org.atlassian.net/browse/PROJ-1",
    "updatedAt": "2026-06-16T10:00:00.000+0000"
  }
]
```

Errors are returned as `{ "error": "..." }` with an appropriate HTTP status
(`400` bad request, `502` Jira upstream error, `500` internal).

## Structure

```
src/main/kotlin/com/oleshchuk/teamties/integration/
  Application.kt            Ktor server: plugins (JSON, logging, status pages), routes
  HttpClientFactory.kt     Shared outbound HTTP client (JSON)
  config/AppConfig.kt      Env-based configuration
  model/Task.kt            Normalized task model returned by the API
  jira/JiraClient.kt       Jira Cloud REST API v3 (read assigned issues)
  jira/JiraDto.kt          Jira wire DTOs
  jira/JiraMappers.kt      JiraIssueDto -> Task
  matrix/MatrixBotClient.kt  Bot login + sendMessage (CS API)
  matrix/BotLoginCheck.kt    Standalone login verification (runBotLoginCheck)
```
