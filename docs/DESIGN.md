# Проєктування системи

Матеріали для розділу «Проєктування» пояснювальної записки. Описує компоненти
системи та потоки даних між ними.

## 1. Загальна архітектура (3 рівні)

```
┌─────────────────────────┐      Matrix CS API (HTTP)      ┌──────────────────────┐
│   Android-застосунок     │ ─────────────────────────────▶│  Matrix homeserver    │
│  (Kotlin, Compose,       │   логін, чати, повідомлення    │  Synapse (Docker)     │
│   Hilt, Retrofit)        │◀────────────────────────────── │  :8008                │
│                          │                                 └──────────────────────┘
│                          │      REST (HTTP)                ┌──────────────────────┐
│                          │ ─────────────────────────────▶ │ Інтеграційний сервіс  │
│                          │  /api/tasks, /api/directory,    │  (Ktor, Kotlin)       │
│                          │  /api/calendar, /api/search     │  :8080                │
└─────────────────────────┘◀────────────────────────────── │   ├─ JiraClient ──────┼──▶ Jira Cloud REST v3
                                                             │   ├─ MatrixBotClient ─┼──▶ Synapse (бот)
                                                             │   ├─ DirectoryRepo    │
                                                             │   ├─ CalendarRepo     │
                                                             │   └─ StatusPoller     │
                                                             └──────────────────────┘
```

- **Android-застосунок** — наявний месенджер на Matrix + нові екрани. Спілкується з
  Matrix homeserver напряму (автентифікація, чати) і з інтеграційним сервісом по REST
  (задачі, довідник, календар, пошук).
- **Matrix homeserver (Synapse)** — self-hosted у Docker; чати, кімнати, користувачі,
  серверний пошук повідомлень.
- **Інтеграційний сервіс (Ktor)** — агрегує й нормалізує дані Jira/довідника/календаря,
  віддає REST API застосунку; містить Matrix-бота (`@collabbot`), який публікує
  оновлення статусів задач у привʼязані кімнати.

## 2. Android-застосунок: модульна чиста архітектура

Кожна фіча — окремий набір Gradle-модулів за єдиним шаблоном:

| Шар | Призначення | Приклад |
|---|---|---|
| `feature.<name>.domain` | сутності, інтерфейси репозиторіїв, use-cases, DI | `feature.tasks.domain` |
| `feature.<name>.presentation` | Compose-екрани, ViewModel, Router, ресурси | `feature.tasks.presentation` |
| `feature.<name>.demo` | фейкова реалізація репозиторію для прев'ю/демо | `feature.tasks.demo` |
| `data.<subsystem>` | Retrofit API, DTO, data-сутності, маппери DTO→data | `data.tasks` |
| `glue.<name>` | біндінг domain-репозиторію на data-реалізацію + маппери data→domain | `glue.tasks` |
| `navigation` | маршрути (`Route`), `Router`-реалізації, граф навігації | `TasksRoute`, `TasksRouterImpl` |

Реалізовані фічі: `init`, `sign-in`, `sign-up`, `chats` (наявні) та нові
**`tasks`**, **`directory`**, **`calendar`**, **`search`**.

**Ключові спільні компоненти:**
- `core.data` — конфігурація мережі (`NetworkConfig` з `baseUrl` Matrix і
  `integrationBaseUrl`), фабрики Retrofit/OkHttp/JSON, `AuthInterceptor`.
- `core.presentation` — `AbstractViewModel`, `WithMviState`, reducer на базі
  `com.oleshchuk.teamties.core.essentials.container.Container` (стани pending/success/error).
- `core.theme` — `MessengerTheme`, `ContainerView` (рендер loading/empty/error +
  pull-to-refresh), спільні компоненти й розміри.
- `core.navigation-dsl` — DSL екрана (`ScreenScope`, `toolbar { … }`, `content { … }`).

Два варіанти збірки: **`app`** (реальні `glue`-реалізації) і **`app-demo`**
(демо-репозиторії, без мережі — для прев'ю й instrumented-тестів).

## 3. Інтеграційний сервіс (Ktor)

| Компонент | Відповідальність |
|---|---|
| `Application` | налаштування Ktor (JSON, логування, обробка помилок), маршрути |
| `AppConfig` | конфіг лише зі змінних середовища (без секретів у коді) |
| `JiraClient` | Jira Cloud REST v3: читання призначених задач, пошук, створення, transition |
| `MatrixBotClient` | логін бота (CS API), `sendMessage`, пошук повідомлень |
| `TaskRoomRepository` | персистентність звʼязку задача↔кімната (JSON-файл) |
| `StatusPoller` | фоновий полінг історії змін статусу в Jira (changelog) → сповіщення ботом про кожен перехід у кімнату |
| `DirectoryRepository` | довідник співробітників із JSON-seed |
| `CalendarRepository` | стаб подій календаря + правило доступності (free/busy) |
| `SearchService` | агрегація результатів Jira + Matrix у єдину модель |

## 4. Потоки даних (основні сценарії)

**4.1. Перегляд «Мої задачі».**
`TasksScreen` → `TasksViewModel` → `GetMyTasksUseCase` → (domain) `TasksRepository`
↦ (glue) `TasksRepositoryImpl` → (data) `TasksDataRepository` → `TasksApi`
`GET /api/tasks?assignee=me` → інтеграційний сервіс → `JiraClient` →
`GET /rest/api/3/search/jql` (Jira). Відповідь мапиться DTO→DataTask→domain Task і
рендериться через `ContainerView`.

**4.2. Створення задачі з чату.**
Контекстне меню чату → діалог → `ChatsViewModel.createTask(roomId, summary)` →
`CreateTaskUseCase` → … → `POST /api/tasks` → `JiraClient.createIssue` (Jira) +
`TaskRoomRepository.link(taskKey, roomId, status)`.

**4.3. Зміна статусу + сповіщення.**
Меню задачі у списку під час відкриття бере реальні переходи задачі з Jira
(`GetTaskDetailsUseCase` → `transitions`), тож пропонує статуси конкретного workflow
(наприклад, Backlog / Selected for Development); якщо переходи недоступні, показує
To Do / In Progress / Done без поточної категорії. Вибір → `ChangeTaskStatusUseCase` → `POST /api/tasks/{key}/transition` →
`JiraClient.transitionIssue`. Окремо `StatusPoller` раз на `POLL_INTERVAL_SECONDS` читає
історію змін кожної відстежуваної задачі (`JiraClient.getStatusChangelog` →
`GET /rest/api/3/issue/{key}/changelog` з пагінацією, лише записи `field == "status"`)
і надсилає в кімнату всі нові переходи в хронологічному порядку одним повідомленням
(`MatrixBotClient.sendMessage(roomId, "🔔 KEY: From → To\n…")`). Id останнього
обробленого запису зберігається в `task-room-links.json` (`lastChangelogId`) лише після
успішного надсилання, тому після перезапуску дублікатів немає. Нова задача отримує
позначку вже під час `link()` (id найновішого запису changelog або `0`), тому перша зміна
статусу оголошується навіть у першому інтервалі опитування. Старі записи без цього
поля при першому опитуванні отримують базову позначку без публікації всієї історії.
Якщо changelog недоступний (помилка, 403), сервіс пише warning і порівнює поточний
статус з `lastStatus`, як раніше.

**4.4. Довідник і «Почати чат».**
`DirectoryScreen` (пошук по імені/відділу) → `GET /api/directory`; картка →
`GET /api/directory/{id}`; «Почати чат» використовує `matrixUserId` співробітника.

**4.5. Календар.**
`CalendarScreen` → `GET /api/calendar?user=me` → `{availability, events[]}`;
банер вільний/зайнятий + список найближчих подій.

**4.6. Наскрізний пошук.**
`SearchScreen` (debounce) → `GET /api/search?q=…` → `SearchService` паралельно
опитує Jira (`text ~`) і Matrix (CS API `/search`), повертає уніфікований список з
типом `TASK`/`MESSAGE`; результати згруповані «Задачі / Повідомлення».

## 5. Конфігурація та безпека

- Жодних секретів у коді. Android: `BuildConfig`/`local.properties`; бекенд:
  змінні середовища (`JIRA_TOKEN`, `BOT_PASSWORD` тощо).
- Згенеровані артефакти (конфіг Synapse, ключі, файли звʼязків, `.env`) — у `.gitignore`.
- Бот має окремий обліковий запис; полінг (а не webhooks) обрано для відтворюваності
  локального середовища без публічного входу (заміна на webhooks описана в README сервісу).
