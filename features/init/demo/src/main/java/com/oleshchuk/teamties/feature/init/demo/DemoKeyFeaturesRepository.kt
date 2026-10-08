package com.oleshchuk.teamties.feature.init.demo

import com.oleshchuk.teamties.core.demo.DemoLanguage
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.init.demo.R
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.feature.init.domain.entities.KeyFeature
import com.oleshchuk.teamties.feature.init.domain.repositories.KeyFeaturesRepository
import kotlinx.coroutines.delay
import java.time.Period
import java.time.ZonedDateTime
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoKeyFeaturesRepository @Inject constructor() : KeyFeaturesRepository {

    override suspend fun getKeyFeatures(): List<KeyFeature> {
        delay(1000)
        return DemoLanguage.pick(englishFeatures, ukrainianFeatures).map { feature ->
            displayTimes[feature.id]?.let { feature.copy(lastDisplayTime = it) } ?: feature
        }
    }

    override suspend fun getDisplayPeriod(): Period {
        return Period.ofDays(30)
    }

    override suspend fun saveDisplayTime(keyFeature: KeyFeature, time: ZonedDateTime) {
        displayTimes[keyFeature.id] = time
    }

    private val displayTimes = ConcurrentHashMap<Id, ZonedDateTime>()

    private val englishFeatures = listOf(
        KeyFeature(
            id = Id(1),
            title = "Instant Messaging: Chat Anytime, Anywhere",
            description = "Stay connected with friends and family in real-time with instant messaging. Whether it's a quick \"hello\" or a long conversation, your messages are delivered instantly, ensuring you're always in touch no matter where you are.",
            image = ImageSource.Resource(R.drawable.init_feature_chat),
        ),
        KeyFeature(
            id = Id(2),
            title = "Secure Communication: Your Conversations, Protected",
            description = "Rest easy knowing that your messages are encrypted and fully protected. Our secure communication feature ensures that your private chats stay private, with end-to-end encryption and top-tier security measures.",
            image = ImageSource.Resource(R.drawable.init_feature_secure),
        ),
        KeyFeature(
            id = Id(3),
            title = "Enhanced Privacy Control: Full Control at Your Fingertips",
            description = "Take control of your privacy with customizable settings that let you decide who can contact you, when and how. From message read receipts to blocking unwanted contacts, you decide who sees your information.",
            image = ImageSource.Resource(R.drawable.init_feature_privacy),
        ),
    )
    private val ukrainianFeatures = listOf(
        KeyFeature(
            id = Id(1),
            title = "Миттєві повідомлення: спілкуйтеся будь-коли й будь-де",
            description = "Будьте на зв’язку з колегами в реальному часі. Коротке «привіт» чи довга розмова — повідомлення доходять миттєво, де б ви не були.",
            image = ImageSource.Resource(R.drawable.init_feature_chat),
        ),
        KeyFeature(
            id = Id(2),
            title = "Безпечне спілкування: ваші розмови під захистом",
            description = "Ваші повідомлення зашифровані й надійно захищені. Наскрізне шифрування та сучасні засоби безпеки гарантують, що приватні чати залишаться приватними.",
            image = ImageSource.Resource(R.drawable.init_feature_secure),
        ),
        KeyFeature(
            id = Id(3),
            title = "Контроль приватності: усе під вашим керуванням",
            description = "Налаштовуйте, хто, коли і як може з вами зв’язатися. Від сповіщень про прочитання до блокування небажаних контактів — ви вирішуєте, хто бачить вашу інформацію.",
            image = ImageSource.Resource(R.drawable.init_feature_privacy),
        ),
    )
}
