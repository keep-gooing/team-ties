# TeamTies: Corporate Interaction System

Information system supporting corporate collaboration between employees, built with Kotlin,
Jetpack Compose, clean architecture, Dagger Hilt and Retrofit. The messenger is the hub. Corporate
services (Jira tasks, employee directory, calendar, cross-cutting search) are planned to integrate
around it.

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

1. **Start the local Matrix homeserver** — see
   [`docker/synapse/README.md`](docker/synapse/README.md):
   ```bash
   cd docker/synapse
   ./setup.sh && docker compose up -d && ./register-users.sh
   ```
   Test users: `@alice`, `@bob` and the bot `@collabbot` (password `password123`).

2. **Build & run the app** (JDK 21):
   ```bash
   JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :app:installDebug
   ```
   Or press **Run** in Android Studio. Sign in as `alice` / `password123`.

## Module layout

Multi-module clean architecture per feature (`feature.<name>.domain` /
`.presentation` / `.demo`), shared data in `data.<subsystem>`, domain↔data binding in
`glue.<name>`. Current features: `init`, `sign-in`, `sign-up`, `chats`.

- **Build** — `app`, `app-demo`, `buildSrc` convention plugins, a version catalog, and the
  `create` script with `templates` for generating new feature modules.
- **Core** — `essentials`, `common-android`, `theme`, `presentation`, `presentation-test`,
  `flow-test`, `navigation-dsl` and `data` (Retrofit client, `ContainerCallAdapter`,
  `AuthInterceptor`, DataStore).
- **Shared layers** — `navigation`, `data` (accounts, session, versioning) and `glue`.
