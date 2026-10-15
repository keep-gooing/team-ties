package com.oleshchuk.teamties.feature.search.demo

import com.oleshchuk.teamties.core.demo.DemoLanguage
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import com.oleshchuk.teamties.feature.search.domain.repositories.SearchRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoSearchRepository @Inject constructor() : SearchRepository {

    private val englishTasks: List<SearchResult> = listOf(
        task("PROJ-1", "Fix login bug on the sign-in screen", "In Progress · High"),
        task("PROJ-2", "Write unit tests for the tasks feature", "To Do · Medium"),
        task("PROJ-3", "Prepare release notes for v1.0", "Done · Low"),
    )

    private val ukrainianTasks: List<SearchResult> = listOf(
        task("PROJ-1", "Виправити баг входу на екрані авторизації", "У роботі · Високий"),
        task("PROJ-2", "Написати юніт-тести для модуля задач", "До виконання · Середній"),
        task("PROJ-3", "Підготувати нотатки до релізу v1.0", "Виконано · Низький"),
    )

    private val englishMessages: List<SearchResult> = listOf(
        message("bob1", "Bob Brown", "@bob:localhost", "Morning! Saw your comment on PROJ-1. I can reproduce the 500 on staging with any password that has a '+' in it."),
        message("bob2", "Bob Brown", "@bob:localhost", "Found it. The nginx rule decodes the body before it reaches the service. Fix is in review: BE-214."),
        message("bob3", "Bob Brown", "@bob:localhost", "Can you retest PROJ-1 once it's deployed and move it to Done if it's fine?"),
        message("carol1", "Carol Clarke", "@carol:localhost", "Hi Olha! Quick check on the v1.0 release. Are we still on track for Friday?"),
        message("carol2", "Carol Clarke", "@carol:localhost", "Good. Do we still need the release notes, or is PROJ-3 closed?"),
        message("carol3", "Carol Clarke", "@carol:localhost", "And please don't forget the unit tests for tasks (PROJ-2). QA wants them before the freeze on Thursday."),
        message("alice1", "Alice Anderson", "@alice:localhost", "Sure. We mock the repositories with MockK and test the use cases separately from the view models."),
        message("alice2", "Alice Anderson", "@alice:localhost", "Stub TasksRepository and return fixed transitions. No need to hit the real API in unit tests."),
        message("david1", "David Davis", "@david:localhost", "Hey! I updated the sign-in error states in Figma, including the one for PROJ-1."),
        message("david2", "David Davis", "@david:localhost", "Yes, keep it. Only clear it when the password is actually wrong."),
    )

    private val ukrainianMessages: List<SearchResult> = listOf(
        message("bob1", "Боб Браун", "@bob:localhost", "Доброго ранку! Бачив твій коментар у PROJ-1. Можу відтворити 500-ку на стейджингу з будь-яким паролем, де є «+»."),
        message("bob2", "Боб Браун", "@bob:localhost", "Знайшов. Правило nginx декодує тіло ще до того, як запит доходить до сервісу. Фікс на рев’ю: BE-214."),
        message("bob3", "Боб Браун", "@bob:localhost", "Перевіриш PROJ-1 після деплою? Якщо все ок, переведи в «Виконано»."),
        message("carol1", "Керол Кларк", "@carol:localhost", "Привіт, Ольго! Швидке питання щодо релізу v1.0: встигаємо до п’ятниці?"),
        message("carol2", "Керол Кларк", "@carol:localhost", "Добре. Нотатки до релізу ще потрібні, чи PROJ-3 закрито?"),
        message("carol3", "Керол Кларк", "@carol:localhost", "І не забудь, будь ласка, про юніт-тести для задач (PROJ-2). QA хоче їх до фрізу в четвер."),
        message("alice1", "Аліса Андерсон", "@alice:localhost", "Звісно. Репозиторії мокаємо через MockK, а юзкейси тестуємо окремо від view model."),
        message("alice2", "Аліса Андерсон", "@alice:localhost", "Зроби заглушку TasksRepository, яка повертає фіксовані переходи. У юніт-тестах справжній API не потрібен."),
        message("david1", "Девід Девіс", "@david:localhost", "Привіт! Оновив у Figma стани помилок на екрані входу, зокрема для PROJ-1."),
        message("david2", "Девід Девіс", "@david:localhost", "Так, лишаємо. Очищаємо лише тоді, коли пароль справді неправильний."),
    )

    override suspend fun search(query: String): List<SearchResult> {
        delay(400)
        val words = query.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val results = DemoLanguage.pick(englishTasks + englishMessages, ukrainianTasks + ukrainianMessages)
        return results.filter { result ->
            val haystack = "${result.title} ${result.subtitle}"
            words.all { haystack.contains(it, ignoreCase = true) }
        }
    }

    private fun task(key: String, title: String, status: String) = SearchResult.TaskResult(
        id = Id(key),
        title = "$key — $title",
        subtitle = status,
        taskKey = key,
        url = "",
    )

    private fun message(id: String, sender: String, chatId: String, text: String) = SearchResult.MessageResult(
        id = Id(id),
        title = sender,
        subtitle = text,
        chatId = Id(chatId),
        chatTitle = sender,
        messageId = Id(id),
    )

}
