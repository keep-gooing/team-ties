# TeamTies: Corporate Interaction System

Information system supporting corporate collaboration between employees, built with Kotlin,
Jetpack Compose, clean architecture, Dagger Hilt and Retrofit. The messenger is the hub. Corporate
services (Jira tasks, employee directory, calendar, cross-cutting search) integrate around it.

The UI is available in English and Ukrainian. English is the default; the language can be switched in the app.

## Architecture (3 tiers)

- **Android app** — the Matrix-based messenger with the corporate service screens. Talks to the Matrix
  homeserver directly (chats) and to the integration service over REST (tasks,
  directory, calendar, search).
- **Matrix homeserver** — self-hosted Synapse in Docker (accounts, rooms, messages).
- **Integration service** — Ktor backend that aggregates Jira /
  calendar / directory data and hosts the `@collabbot` Matrix bot.

## Tech stack

| Area | Version |
|---|---|
| Android Gradle Plugin | 8.13.2 |
| Kotlin | 2.3.0 |
| Gradle | 8.14.2 |
| Compose BOM | 2025.12.01 |
| Dagger Hilt | 2.57.2 (KSP 2.3.4) |
| Retrofit / OkHttp | 3.0.0 / 5.3.2 |
| Coroutines | 1.10.2 |

## Getting started

0. **Quick start** — `./scripts/start-backend.sh` brings up Synapse and the integration
   service in one command (copy `scripts/.env.example` to `scripts/.env` first to
   enable Jira). The manual steps below do the same piece by piece.

1. **Start the local Matrix homeserver** — see
   [`docker/synapse/README.md`](docker/synapse/README.md):
   ```bash
   cd docker/synapse
   ./setup.sh && docker compose up -d && ./register-users.sh
   ```
   Test users: `@alice`, `@bob`, `@carol`, `@david` and the bot `@collabbot` (password `password123`).

2. **Build & run the app** (JDK 21):
   ```bash
   JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :app:installDebug
   ```
   Or press **Run** in Android Studio. Sign in as `alice` / `password123`.

### Server addresses

`app/build.gradle.kts` reads three optional keys from `local.properties` (git-ignored)
into `BuildConfig`, and
[`AppConfigModule.kt`](app/src/main/java/com/oleshchuk/teamties/di/AppConfigModule.kt)
passes them to the app. Without the keys the emulator defaults are used:
`http://10.0.2.2:8008/_matrix/client/v3/`, `http://10.0.2.2:8080/` and
`@collabbot:localhost`.

Example for a phone on the same Wi-Fi network as the computer (replace
`192.168.1.50` with the computer's LAN IP):

```properties
MATRIX_BASE_URL=http://192.168.1.50:8008/_matrix/client/v3/
INTEGRATION_BASE_URL=http://192.168.1.50:8080/
BOT_USER_ID=@collabbot:localhost
```

Rebuild the app after changing these values.

## Module layout

Multi-module clean architecture per feature (`feature.<name>.domain` /
`.presentation` / `.demo`), shared data in `data.<subsystem>`, domain↔data binding in
`glue.<name>`. Current features: `init`, `sign-in`, `sign-up`, `home`, `chats`, `tasks`,
`directory`, `calendar`, `search`.

- **Build** — `app`, `app-demo`, `buildSrc` convention plugins, a version catalog, and the
  `create` script with `templates` for generating new feature modules.
- **Core** — `essentials`, `common-android`, `theme`, `presentation`, `presentation-test`,
  `navigation-dsl` and `data` (Retrofit client, `ContainerCallAdapter`, `AuthInterceptor`,
  DataStore).
- **Shared layers** — `navigation`, `data` (accounts, session, versioning) and `glue`.

## Features

- **Sign-in and sign-up** through the Matrix Client-Server API (`/login`, `/register`).
- **Chats** — Matrix rooms with unread counters and an unread filter, the conversation
  screen with messaging, direct chats, attachments, per-chat appearance settings,
  chat deletion with confirmation, and creating a Jira task from a message.
- **Tasks** — Jira issues with status changes; the `@collabbot` bot posts status
  change notifications to chats.
- **Directory**, **calendar**, cross-cutting **search** and the **home** screen, served
  by the integration service REST API.
- **Localization** — English and Ukrainian (`values-uk`).
- **Local environment** — Synapse in Docker, backend start scripts and CI configuration.
- **Tests** — unit tests, Roborazzi screenshot tests, backend unit and
  integration tests, and end-to-end tests against real Synapse and Jira.

## Documentation

- [integration-service/README.md](integration-service/README.md) — backend API reference.
- [Synapse README](docker/synapse/README.md) — local Matrix homeserver setup.

## Testing

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew testDebugUnitTest      # Android JVM unit tests
cd integration-service && ./gradlew test                                   # backend unit + integration tests
./gradlew :app:connectedDebugAndroidTest                                   # end-to-end tests (device + ./scripts/start-backend.sh)
./gradlew :app-demo:connectedDebugAndroidTest                              # demo build instrumented test (needs a device)
```

Code coverage is measured with [Kover](https://github.com/Kotlin/kotlinx-kover):

```bash
./gradlew koverHtmlReportCoverage koverXmlReportCoverage                   # merged report for all Android modules (debug + JVM)
cd integration-service && ./gradlew koverHtmlReport koverXmlReport         # backend report
```

Reports are written to `build/reports/kover/` and `integration-service/build/reports/kover/`.
Generated code (Hilt and Dagger factories, `HiltWrapper_*`, `@Module` classes,
`BuildConfig`, `R`, Compose singletons) and `@Preview` functions are excluded. To get
the unfiltered figure, add `-Pkover.includeGenerated=true`.

> The chats module also has Roborazzi screenshot tests with committed reference images;
> run them with `:features:chats:presentation:testDebugUnitTest` (the references are
> recorded for the `debug` variant). The aggregate `test` task additionally runs the `release` variant,
> whose pixel-exact comparison is environment-sensitive.
