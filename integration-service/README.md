# Integration Service

Ktor (Kotlin) backend that sits between the Android messenger and corporate
services: Jira tasks (read, create, transition), employee directory, calendar,
cross-cutting search, and the `@collabbot` Matrix bot that posts task status
changes into the linked chat room.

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
| `JIRA_PROJECT_KEY` | creating tasks | `PROJ` |
| `MATRIX_BASE_URL` | bot | `http://localhost:8008` (default) |
| `BOT_USER` | bot | `collabbot` |
| `BOT_PASSWORD` | bot | `password123` |
| `POLL_INTERVAL_SECONDS` | status polling | `60` (default, min `5`) |
| `LINKS_FILE` | status polling | `data/task-room-links.json` (default) |
| `DIRECTORY_FILE` | directory | path to seed JSON (default: bundled sample) |

`/health` works without any configuration; reading/creating tasks requires the
Jira vars (creating also needs `JIRA_PROJECT_KEY`); the bot logs in and the
status poller starts only when the Matrix vars are set.

## Connect Jira (one-off)

1. Have a Jira Cloud site (a free one from
   [atlassian.com/software/jira/free](https://www.atlassian.com/software/jira/free) is enough)
   on which you are an administrator.
2. Create an API token at
   [id.atlassian.com → Security → API tokens](https://id.atlassian.com/manage-profile/security/api-tokens).
3. In `scripts/.env` set `JIRA_BASE_URL` (`https://<site>.atlassian.net`), `JIRA_EMAIL`
   (the Atlassian account email), `JIRA_TOKEN` and `JIRA_PROJECT_KEY` (e.g. `PROJ`).
4. Run `./scripts/jira-setup.sh` from the repo root. It checks the credentials,
   creates the project as a company-managed Kanban project (To Do → In Progress →
   Done, the statuses the app offers) if it does not exist, and seeds three demo
   issues assigned to you when "My Tasks" is empty. Re-running it is harmless.
5. Restart the service (`kill $(lsof -ti :8080) && ./scripts/start-backend.sh`);
   `/health` must report `"jiraConfigured": true`.

Issues created from a chat are assigned to the token owner, so they show up in
"My Tasks" (`assignee = currentUser()`).

## Run locally

From `integration-service/` (JDK 21 required):

```bash
export JIRA_BASE_URL="https://your-org.atlassian.net"
export JIRA_EMAIL="you@your-org.com"
export JIRA_TOKEN="••••••"
export MATRIX_BASE_URL="http://localhost:8008"   # local Synapse 
export BOT_USER="collabbot"
export BOT_PASSWORD="password123"

JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew run
```

### Verify the Matrix bot login on its own

Requires the local Synapse to be running (`docker/synapse`):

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
    "assignee": "Alice Anderson",
    "url": "https://your-org.atlassian.net/browse/PROJ-1",
    "updatedAt": "2026-10-16T10:00:00.000+0000"
  }
]
```

### `POST /api/tasks` — create a task from a chat message

Creates a Jira issue in `JIRA_PROJECT_KEY` and links it to the originating
Matrix room (so status changes can later be posted back there).

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"roomId":"!abc:localhost","summary":"Investigate flaky login","description":"Reported in the team chat"}'
```
Responds `201 Created` with the created `Task` (same shape as above). `roomId`
is optional (omit it for tasks created outside a chat); when present the task is
tracked for status notifications.

Optional fields: `priority` (`Highest`…`Lowest`) and `dueDate` (`yyyy-MM-dd`). If the
project's create screen lacks those fields, the issue is created without them.

### `GET /api/tasks/{key}` — task details

One issue with its plain-text description, the workflow transitions Jira allows
right now, the comment thread and the linked chat room (if it was created from chat).

```bash
curl http://localhost:8080/api/tasks/PROJ-1
```

### `POST /api/tasks/{key}/comments` — add a comment

```bash
curl -X POST http://localhost:8080/api/tasks/PROJ-1/comments \
  -H 'Content-Type: application/json' -d '{"body":"On it"}'
```

### `POST /api/tasks/{key}/transition` — change status

```bash
curl -X POST http://localhost:8080/api/tasks/PROJ-1/transition \
  -H 'Content-Type: application/json' \
  -d '{"status":"In Progress"}'
```
The `status` is matched against the available workflow transitions (by target
status name or transition name, case-insensitively). Responds with the updated
`Task`. If the task is tracked, the stored last-seen status is updated so the
poller does not re-announce this change.

Errors are returned as `{ "error": "..." }` with an appropriate HTTP status
(`400` bad request, `502` Jira upstream error, `500` internal).

### `GET /api/directory` and `GET /api/directory/{id}` — employee directory

Read-only org directory. Returns employees with their department, role and
Matrix id (so the app can start a chat).

```bash
curl http://localhost:8080/api/directory
curl http://localhost:8080/api/directory/1
```
```json
{
  "id": "1",
  "name": "Alice Anderson",
  "department": "Engineering",
  "role": "Android Developer",
  "email": "alice@corp.local",
  "matrixUserId": "@alice:localhost"
}
```

**Data source.** The directory is seeded from a JSON file. By default the bundled
`src/main/resources/directory.sample.json` is used; set `DIRECTORY_FILE` to point
at your own file. To replace this with a real HR/LDAP source, swap
`DirectoryRepository` for an implementation that queries your HR API or an LDAP
server (e.g. map LDAP `cn`/`department`/`title` and a `matrixUserId` attribute to
`Employee`) — the route and the app contract stay unchanged.

### `GET /api/calendar?user=me` — upcoming events + availability

Read-only calendar overview: the user's free/busy status now and a list of
upcoming events.

```bash
curl "http://localhost:8080/api/calendar?user=me"
```
```json
{
  "availability": "FREE",
  "events": [
    { "id": "1", "title": "Daily standup",
      "start": "2026-10-16T18:08:20Z", "end": "2026-10-16T18:23:20Z",
      "location": "Room A / Matrix" }
  ]
}
```

**Data source.** A deterministic **stub** (`CalendarRepository`) synthesises a few
events relative to "now" so the screen always has upcoming items without external
credentials — the simplest reproducible option for this project. To use a real
source, replace `CalendarRepository.upcomingEvents` with a Google Calendar API
call (OAuth) or a CalDAV `REPORT` query; the `availability` rule and the app
contract stay the same.

### `GET /api/search?q=...` — cross-cutting search

Aggregates Jira issues (`text ~ "<q>"`) and Matrix messages (CS API search, in
rooms the bot belongs to) into one unified result list. Each result carries a
`type` (`TASK` or `MESSAGE`) and the fields needed to navigate to it.

```bash
curl "http://localhost:8080/api/search?q=login"
```
```json
{
  "query": "login",
  "results": [
    { "type": "TASK", "id": "PROJ-1", "title": "PROJ-1 — Fix login",
      "subtitle": "In Progress", "url": "https://acme.atlassian.net/browse/PROJ-1" },
    { "type": "MESSAGE", "id": "$evt", "title": "@alice:localhost",
      "subtitle": "the login screen is broken", "roomId": "!room:localhost", "eventId": "$evt" }
  ]
}
```

Each source is queried independently: if Jira or Matrix is not configured (or a
source errors), it simply contributes nothing rather than failing the request.
Matrix search only covers rooms the bot is a member of.

## Status notifications (polling)

When Matrix + Jira are configured, a background job polls Jira every
`POLL_INTERVAL_SECONDS` for the tracked tasks (those created via `POST
/api/tasks` with a `roomId`). On every cycle it reads the issue's status history
from `GET /rest/api/3/issue/{key}/changelog` (all pages, only items with
`field == "status"`) and posts every transition newer than the last one it has
already handled, oldest first, as one message with a line per transition:

```
🔔 PROJ-1: Backlog → In Progress
🔔 PROJ-1: In Progress → Done
https://acme.atlassian.net/browse/PROJ-1
```

so a task moved twice between two polls is reported with both steps.

The task↔room links are persisted to `LINKS_FILE` together with the last
announced status (`lastStatus`) and the id of the last handled changelog entry
(`lastChangelogId`). The marker is written only after the message was sent, so
a restart neither repeats nor loses transitions. The format stays backward
compatible:

- a task created through `POST /api/tasks` is linked with the id of its newest
  changelog entry at creation time (`0` if it has none), so every transition
  made after that, including in the first polling interval, is announced;
- a record without `lastChangelogId` (written by an older version) is baselined
  on its first poll: if the newest transition already ends in `lastStatus`
  nothing is posted, otherwise only the transitions after the last one that
  ended in `lastStatus` are posted, never the whole history;
- a task with no status history gets marker `0`, so its first transition is
  announced.

If the changelog cannot be read (network error, 4xx such as `403`, 5xx), the
poller logs a warning and falls back to comparing the current status with
`lastStatus` (`🔔 PROJ-1: To Do → Done`). After such a fallback message the
marker is cleared, and once the changelog is reachable again the record is
baselined against the announced status, so the same change is not posted twice.

**Why polling, and how to move to webhooks.** Polling is used here because it is
simple, requires no public ingress, and is robust for a self-hosted single-server
setup: the service only needs outbound access to Jira. Its trade-offs are
latency (changes surface only on the next poll) and wasted requests when nothing
changes. The natural upgrade is Jira webhooks: register a webhook on the Jira
project pointing at a new `POST /webhooks/jira` endpoint, verify its secret, and
publish the status change immediately via the same `MatrixBotClient` — reusing
the existing task↔room link store. That requires the service to be reachable
from Jira Cloud (public URL or tunnel), which is why polling is the safer
default for a local, self-hosted setup.

## Structure

```
src/main/kotlin/com/oleshchuk/teamties/integration/
  Application.kt                 Ktor server: plugins (JSON, logging, status pages), routes
  HttpClientFactory.kt           Shared outbound HTTP client (JSON)
  config/AppConfig.kt            Env-based configuration
  model/Task.kt                  Task, details, transitions and comments returned by the API
  jira/JiraClient.kt             Jira Cloud REST API v3: search, details, create, transition,
                                 comments, changelog, project setup
  jira/JiraDto.kt                Issue and search wire DTOs
  jira/JiraActionDto.kt          Create, transition, comment and account wire DTOs
  jira/JiraRequestBuilders.kt    Request bodies for create, comment, project and transition
  jira/JiraTransitions.kt        Matching a requested status to a workflow transition
  jira/JiraChangelog.kt          Changelog DTOs and status-change extraction
  jira/JiraMappers.kt            Jira DTOs -> API models, ADF -> plain text
  jira/JiraSetup.kt              Project and demo issue setup (scripts/jira-setup.sh)
  matrix/MatrixBotClient.kt      Bot login, room join, sendMessage and message search (CS API)
  matrix/MatrixDto.kt            Login, send, sync and joined-rooms wire DTOs
  matrix/MatrixSearchDto.kt      Message search wire DTOs
  matrix/BotLoginCheck.kt        Standalone login verification (runBotLoginCheck)
  links/                         Task↔room links persisted to LINKS_FILE
  polling/StatusPoller.kt        Periodic Jira status polling for linked tasks
  notifications/                 Bot message formatting
  directory/                     Employee model and JSON-seeded repository
  calendar/                      Calendar models and stub repository
  search/                        Aggregated Jira + Matrix search
```
