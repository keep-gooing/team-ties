# Тестування та відтворення середовища

Матеріали для розділу «Тестування» пояснювальної записки: інструкція відтворення
середовища, перелік ендпоінтів, перелік тестів і сценарії тестування у форматі
«вхід — дія — очікуваний результат».

## 1. Відтворення середовища

**Вимоги:** JDK 21, Docker (Desktop) з Compose v2, Android SDK, емулятор Android.

```bash
# 1. Локальний Matrix homeserver (Synapse) + тестові акаунти
cd docker/synapse
./setup.sh && docker compose up -d && ./register-users.sh
#   акаунти: @alice, @bob, @collabbot (пароль password123)

# 2. Інтеграційний сервіс (Ktor)
cd ../../integration-service
export JIRA_BASE_URL=… JIRA_EMAIL=… JIRA_TOKEN=… JIRA_PROJECT_KEY=PROJ
export MATRIX_BASE_URL=http://localhost:8008 BOT_USER=collabbot BOT_PASSWORD=password123
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew run     # http://localhost:8080

# 3. Android-застосунок
cd ..
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :app:installDebug    # або Run в Android Studio
```

> Без Jira-креденшелів сервіс стартує, `/health` працює, а `/api/tasks`/`/api/search`
> повертають порожні/обмежені результати. Довідник і календар працюють без жодної
> зовнішньої конфігурації (seed/стаб).

## 2. Перелік ендпоінтів інтеграційного сервісу

| Метод | Шлях | Опис |
|---|---|---|
| GET | `/health` | статус сервісу + прапорці конфігурації |
| GET | `/api/tasks?assignee=me` | мої задачі з Jira |
| POST | `/api/tasks` | створити задачу (`roomId`, `summary`, `description?`) |
| POST | `/api/tasks/{key}/transition` | змінити статус (`status`) |
| GET | `/api/directory` | список співробітників |
| GET | `/api/directory/{id}` | картка співробітника (404 якщо немає) |
| GET | `/api/calendar?user=me` | доступність + найближчі події |
| GET | `/api/search?q=…` | наскрізний пошук (задачі + повідомлення) |

Деталі запитів/відповідей — у `integration-service/README.md`.

## 3. Автоматизовані тести

**Юніт-тести (Android, JVM):**
- `feature.tasks.domain`: `GetMyTasksUseCase`, `TaskStatus`, create/transition use-cases.
- `feature.directory.domain`: `GetDirectoryUseCase`, `GetEmployeeUseCase`.
- `feature.calendar.domain`: `GetCalendarUseCase`.
- `feature.search.domain`: `SearchUseCase` (порожній запит).
- `data`: маппери DTO→data для tasks/directory/calendar/search.
- `glue`: маппери data→domain для tasks/directory/calendar/search.
- `feature.chats.presentation`: `ChatsViewModelTest` (+ скріншот-тести Roborazzi).

**Юніт-/інтеграційні тести (інтеграційний сервіс):**
- маппінг Jira DTO→Task, парсинг конфігу, побудова тіл запитів Jira;
- формування повідомлення-сповіщення; `TaskRoomRepository` (round-trip);
- `StatusPoller` (сповіщення лише за зміни статусу);
- `CalendarRepository` (доступність free/busy), `DirectoryRepository` (seed);
- **інтеграційні**: `GET /api/tasks` і `GET /api/search` через Ktor `testApplication`
  з мок-Jira та мок-Matrix.

**Instrumented-тест (Android):** `OpenTasksInstrumentedTest` — наскрізний сценарій
«відкрити Мої задачі → побачити список» на демо-збірці.

**Статичний аналіз і локалізація:** `./gradlew lintDebug` перевіряє всі модулі, зокрема
повноту українського перекладу (відсутні переклади є помилкою збірки). Збірка й тести
запускаються в CI (`.github/workflows/ci.yml`).

**Як запускати:**
```bash
# усі JVM-тести Android-модулів (debug-варіант)
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew testDebugUnitTest
# тести інтеграційного сервісу
cd integration-service && JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew test
# instrumented-тест (потрібен емулятор/пристрій)
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :app-demo:connectedDebugAndroidTest
```

> Скріншот-тести Roborazzi (модуль `chats`) записані для `debug`-варіанта і проходять
> у `testDebugUnitTest`. Агрегатна задача `test` додатково запускає `release`-варіант,
> піксельне порівняння якого чутливе до середовища рендерингу.

## 4. Сценарії тестування (вхід — дія — очікуваний результат)

| # | Вхід | Дія | Очікуваний результат |
|---|---|---|---|
| Т1 | Synapse запущено | `docker compose up`, `curl /_matrix/client/versions` | 200 зі списком версій |
| Т2 | акаунт `alice/password123` | логін у застосунку | успішний вхід, відкривається головний екран |
| Т3 | два акаунти | надіслати повідомлення в кімнату | повідомлення доставлено й відображається |
| Т4 | сервіс запущено | `GET /health` | `{"status":"ok",…}` |
| Т5 | бот налаштовано | старт сервісу / `runBotLoginCheck` | `Bot login OK: @collabbot:localhost` |
| Т6 | Jira налаштовано | `GET /api/tasks?assignee=me` | список призначених задач у JSON |
| Т7 | екран «Мої задачі» | відкрити з тулбару Chats | список задач, стани loading/empty/error |
| Т8 | повідомлення в чаті | «Створити задачу в Jira» → діалог → Створити | задача створюється, звʼязок задача↔кімната збережено |
| Т9 | задача у списку | змінити статус через меню | статус змінюється в Jira, оновлюється у списку |
| Т10 | відстежувана задача | змінити статус у Jira | бот пише `🔔 KEY → Status` у привʼязану кімнату |
| Т11 | екран «Довідник» | пошук по імені/відділу | список фільтрується; картка відкривається |
| Т12 | картка співробітника | «Почати чат» | перехід до чату з цим користувачем |
| Т13 | екран «Календар» | відкрити | банер доступності + список найближчих подій |
| Т14 | екран «Пошук» | ввести запит | згруповані результати «Задачі / Повідомлення»; тап → перехід |

> Сценарії Т6, Т8–Т10, Т14 (реальні дані Jira/Matrix) потребують налаштованих
> креденшелів Jira та членства бота в кімнаті; решта відтворюються на демо-даних
> та локальному Synapse.
