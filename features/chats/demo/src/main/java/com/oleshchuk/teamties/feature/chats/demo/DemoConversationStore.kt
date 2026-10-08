package com.oleshchuk.teamties.feature.chats.demo

import com.oleshchuk.teamties.core.demo.DemoLanguage
import com.oleshchuk.teamties.core.demo.DemoRoomBot
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoConversationStore @Inject constructor() : DemoRoomBot {

    private val conversationsByLanguage = mutableMapOf<String, LinkedHashMap<Id, Conversation>>()
    private var nextMessageId = 0L

    private val conversations: LinkedHashMap<Id, Conversation>
        get() = conversationsByLanguage.getOrPut(DemoLanguage.code) {
            linkedMapOf<Id, Conversation>().also { if (DemoLanguage.isUkrainian) seedUkrainian(it) else seedEnglish(it) }
        }

    private fun seedEnglish(target: MutableMap<Id, Conversation>) {
        val now = System.currentTimeMillis()
        target.add(
            id = Id("@bob:localhost"),
            title = "Bob Brown",
            unreadCount = 3,
            messages = listOf(
                incoming("Bob", "Morning! Saw your comment on PROJ-1. I can reproduce the 500 on staging with any password that has a '+' in it.", now - 3 * HOUR),
                outgoing("Morning! Yes, same on my side. The app sends the form as x-www-form-urlencoded, so I suspect the '+' turns into a space somewhere.", now - 3 * HOUR + 4 * MINUTE),
                incoming("Bob", "Probably on our side. The auth endpoint decodes the body twice after the last proxy update.", now - 3 * HOUR + 9 * MINUTE),
                incoming("Bob", "I'll check the gateway logs and get back to you.", now - 3 * HOUR + 10 * MINUTE),
                outgoing("Thanks. Meanwhile I'll switch the client to a JSON body, we wanted that anyway.", now - 3 * HOUR + 12 * MINUTE),
                incoming("Bob", "Found it. The nginx rule decodes the body before it reaches the service. Fix is in review: BE-214.", now - 50 * MINUTE),
                incoming("Bob", "Should be on staging in about an hour.", now - 49 * MINUTE),
                incoming("Bob", "Can you retest PROJ-1 once it's deployed and move it to Done if it's fine?", now - 12 * MINUTE),
            ),
        )
        target.add(
            id = Id("@carol:localhost"),
            title = "Carol Clarke",
            unreadCount = 1,
            messages = listOf(
                incoming("Carol", "Hi Olha! Quick check on the v1.0 release. Are we still on track for Friday?", now - 5 * HOUR),
                outgoing("Hi! Mostly yes. The login bug (PROJ-1) is the only blocker, Bob is already on the backend part.", now - 5 * HOUR + 6 * MINUTE),
                incoming("Carol", "Good. Do we still need the release notes, or is PROJ-3 closed?", now - 5 * HOUR + 8 * MINUTE),
                outgoing("PROJ-3 is done, the draft is in Confluence. Could you review the wording in the \"What's new\" section?", now - 5 * HOUR + 11 * MINUTE),
                incoming("Carol", "Sure, I'll look after the planning meeting.", now - 5 * HOUR + 12 * MINUTE),
                incoming("Carol", "Read it. Looks good, I'd only move the calendar sync to the top, it's what customers asked for most.", now - 2 * HOUR),
                outgoing("Makes sense, updated.", now - 2 * HOUR + 15 * MINUTE),
                incoming("Carol", "And please don't forget the unit tests for tasks (PROJ-2). QA wants them before the freeze on Thursday.", now - 35 * MINUTE),
            ),
        )
        target.add(
            id = Id("@alice:localhost"),
            title = "Alice Anderson",
            unreadCount = 0,
            messages = listOf(
                outgoing("Alice, do you have a minute? I'm starting PROJ-2 and want to follow the same approach as in chats.", now - 26 * HOUR),
                incoming("Alice", "Sure. We mock the repositories with MockK and test the use cases separately from the view models.", now - 26 * HOUR + 3 * MINUTE),
                incoming("Alice", "For flows use Turbine, there are examples in ChatsViewModelTest.", now - 26 * HOUR + 4 * MINUTE),
                outgoing("Got it. What about the status transitions? They depend on Jira.", now - 26 * HOUR + 10 * MINUTE),
                incoming("Alice", "Stub TasksRepository and return fixed transitions. No need to hit the real API in unit tests.", now - 26 * HOUR + 14 * MINUTE),
                outgoing("Perfect, thanks! I'll open a PR tomorrow, could you review it?", now - 26 * HOUR + 16 * MINUTE),
                incoming("Alice", "Of course, just add me as a reviewer.", now - 25 * HOUR),
            ),
        )
        target.add(
            id = Id("@david:localhost"),
            title = "David Davis",
            unreadCount = 0,
            messages = listOf(
                incoming("David", "Hey! I updated the sign-in error states in Figma, including the one for PROJ-1.", now - 3 * DAY),
                incoming("David", "Instead of a generic error we now show \"Something went wrong, please try again\" with a retry button.", now - 3 * DAY + 2 * MINUTE),
                outgoing("Nice, much better than the toast. Do we keep the password field filled after an error?", now - 3 * DAY + 20 * MINUTE),
                incoming("David", "Yes, keep it. Only clear it when the password is actually wrong.", now - 3 * DAY + 25 * MINUTE),
                outgoing("Ok, I'll implement it together with the fix.", now - 3 * DAY + 27 * MINUTE),
            ),
        )
    }

    private fun seedUkrainian(target: MutableMap<Id, Conversation>) {
        val now = System.currentTimeMillis()
        target.add(
            id = Id("@bob:localhost"),
            title = "Боб Браун",
            unreadCount = 3,
            messages = listOf(
                incoming("Боб", "Доброго ранку! Бачив твій коментар у PROJ-1. Можу відтворити 500-ку на стейджингу з будь-яким паролем, де є «+».", now - 3 * HOUR),
                outgoing("Доброго! Так, у мене те саме. Застосунок надсилає форму як x-www-form-urlencoded, тож підозрюю, що «+» десь перетворюється на пробіл.", now - 3 * HOUR + 4 * MINUTE),
                incoming("Боб", "Схоже, проблема на нашому боці. Після останнього оновлення проксі auth-ендпоінт декодує тіло запиту двічі.", now - 3 * HOUR + 9 * MINUTE),
                incoming("Боб", "Перевірю логи гейтвея і відпишу.", now - 3 * HOUR + 10 * MINUTE),
                outgoing("Дякую. А я поки переведу клієнт на JSON, ми й так це планували.", now - 3 * HOUR + 12 * MINUTE),
                incoming("Боб", "Знайшов. Правило nginx декодує тіло ще до того, як запит доходить до сервісу. Фікс на рев’ю: BE-214.", now - 50 * MINUTE),
                incoming("Боб", "Приблизно за годину буде на стейджингу.", now - 49 * MINUTE),
                incoming("Боб", "Перевіриш PROJ-1 після деплою? Якщо все ок, переведи в «Виконано».", now - 12 * MINUTE),
            ),
        )
        target.add(
            id = Id("@carol:localhost"),
            title = "Керол Кларк",
            unreadCount = 1,
            messages = listOf(
                incoming("Керол", "Привіт, Ольго! Швидке питання щодо релізу v1.0: встигаємо до п’ятниці?", now - 5 * HOUR),
                outgoing("Привіт! Загалом так. Єдиний блокер — баг із входом (PROJ-1), Боб уже займається бекендом.", now - 5 * HOUR + 6 * MINUTE),
                incoming("Керол", "Добре. Нотатки до релізу ще потрібні, чи PROJ-3 закрито?", now - 5 * HOUR + 8 * MINUTE),
                outgoing("PROJ-3 готово, чернетка в Confluence. Можеш глянути формулювання в розділі «Що нового»?", now - 5 * HOUR + 11 * MINUTE),
                incoming("Керол", "Звісно, подивлюся після планування.", now - 5 * HOUR + 12 * MINUTE),
                incoming("Керол", "Прочитала. Усе добре, я б лише підняла синхронізацію календаря нагору — клієнти найчастіше про неї просили.", now - 2 * HOUR),
                outgoing("Слушно, оновила.", now - 2 * HOUR + 15 * MINUTE),
                incoming("Керол", "І не забудь, будь ласка, про юніт-тести для задач (PROJ-2). QA хоче їх до фрізу в четвер.", now - 35 * MINUTE),
            ),
        )
        target.add(
            id = Id("@alice:localhost"),
            title = "Аліса Андерсон",
            unreadCount = 0,
            messages = listOf(
                outgoing("Алісо, маєш хвилинку? Беруся за PROJ-2 і хочу зробити так само, як у чатах.", now - 26 * HOUR),
                incoming("Аліса", "Звісно. Репозиторії мокаємо через MockK, а юзкейси тестуємо окремо від view model.", now - 26 * HOUR + 3 * MINUTE),
                incoming("Аліса", "Для flow бери Turbine, приклади є в ChatsViewModelTest.", now - 26 * HOUR + 4 * MINUTE),
                outgoing("Зрозуміла. А що з переходами статусів? Вони ж залежать від Jira.", now - 26 * HOUR + 10 * MINUTE),
                incoming("Аліса", "Зроби заглушку TasksRepository, яка повертає фіксовані переходи. У юніт-тестах справжній API не потрібен.", now - 26 * HOUR + 14 * MINUTE),
                outgoing("Супер, дякую! Завтра відкрию PR, переглянеш?", now - 26 * HOUR + 16 * MINUTE),
                incoming("Аліса", "Авжеж, просто додай мене в рев’юери.", now - 25 * HOUR),
            ),
        )
        target.add(
            id = Id("@david:localhost"),
            title = "Девід Девіс",
            unreadCount = 0,
            messages = listOf(
                incoming("Девід", "Привіт! Оновив у Figma стани помилок на екрані входу, зокрема для PROJ-1.", now - 3 * DAY),
                incoming("Девід", "Замість загальної помилки тепер показуємо «Щось пішло не так, спробуйте ще раз» із кнопкою повтору.", now - 3 * DAY + 2 * MINUTE),
                outgoing("Клас, набагато краще за тост. Поле пароля після помилки лишаємо заповненим?", now - 3 * DAY + 20 * MINUTE),
                incoming("Девід", "Так, лишаємо. Очищаємо лише тоді, коли пароль справді неправильний.", now - 3 * DAY + 25 * MINUTE),
                outgoing("Ок, зроблю разом із фіксом.", now - 3 * DAY + 27 * MINUTE),
            ),
        )
    }

    @Synchronized
    fun chats(): List<Chat> = conversations.map { (id, conversation) ->
        val last = conversation.messages.lastOrNull()
        Chat.Default(
            id = id,
            title = conversation.title,
            lastMessage = last?.preview(),
            unreadMessageCount = conversation.unreadCount,
            lastMessageAt = last?.sentAt ?: 0L,
        )
    }.sortedByDescending { it.lastMessageAt }

    @Synchronized
    fun messages(chatId: Id): List<Message> {
        val conversation = conversationOf(chatId)
        conversation.unreadCount = 0
        return conversation.messages.toList()
    }

    @Synchronized
    fun append(chatId: Id, message: (Id) -> Message) {
        conversationOf(chatId).messages += message(Id(++nextMessageId))
    }

    @Synchronized
    override fun post(roomId: String, text: String) {
        val conversation = conversationOf(Id(roomId))
        conversation.messages += incoming(DemoLanguage.pick(BOT_NAME, BOT_NAME_UK), text, System.currentTimeMillis())
        conversation.unreadCount++
    }

    @Synchronized
    fun createIfAbsent(chatId: Id, title: String) {
        if (chatId !in conversations) conversations.add(chatId, title, 0, emptyList())
    }

    @Synchronized
    fun remove(chatId: Id) {
        conversations.remove(chatId)
    }

    private fun conversationOf(chatId: Id): Conversation {
        return conversations.getOrPut(chatId) { Conversation(chatId.value, 0) }
    }

    private fun MutableMap<Id, Conversation>.add(id: Id, title: String, unreadCount: Int, messages: List<Message>) {
        this[id] = Conversation(title, unreadCount).apply { this.messages += messages }
    }

    private fun incoming(sender: String, text: String, sentAt: Long) = Message(
        id = Id(++nextMessageId),
        sender = sender,
        text = text,
        sentAt = sentAt,
        isMine = false,
    )

    private fun outgoing(text: String, sentAt: Long) = Message(
        id = Id(++nextMessageId),
        sender = "me",
        text = text,
        sentAt = sentAt,
        isMine = true,
    )

    private fun Message.preview(): String = text.ifBlank { attachment?.name.orEmpty() }

    private class Conversation(
        val title: String,
        var unreadCount: Int,
    ) {
        val messages = mutableListOf<Message>()
    }

    private companion object {
        const val MINUTE = 60 * 1000L
        const val HOUR = 60 * MINUTE
        const val DAY = 24 * HOUR
        const val BOT_NAME = "TeamTies Bot"
        const val BOT_NAME_UK = "Бот TeamTies"
    }

}
