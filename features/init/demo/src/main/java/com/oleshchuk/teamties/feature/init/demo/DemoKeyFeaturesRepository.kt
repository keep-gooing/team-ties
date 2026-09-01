package com.oleshchuk.teamties.feature.init.demo

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.feature.init.domain.entities.KeyFeature
import com.oleshchuk.teamties.feature.init.domain.repositories.KeyFeaturesRepository
import kotlinx.coroutines.delay
import java.time.Period
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoKeyFeaturesRepository @Inject constructor() : KeyFeaturesRepository {

    override suspend fun getKeyFeatures(): List<KeyFeature> {
        delay(1000)
        return keyFeatures.toList()
    }

    override suspend fun getDisplayPeriod(): Period {
        return Period.ofDays(30)
    }

    override suspend fun saveDisplayTime(keyFeature: KeyFeature, time: ZonedDateTime) {
        keyFeatures = keyFeatures.map {
            if (it.id == keyFeature.id) {
                it.copy(lastDisplayTime = time)
            } else {
                it
            }
        }
    }

    private var keyFeatures = listOf(
        KeyFeature(
            id = Id(1),
            title = "Instant Messaging: Chat Anytime, Anywhere",
            description = "Stay connected with friends and family in real-time with instant messaging. Whether it's a quick \"hello\" or a long conversation, your messages are delivered instantly, ensuring you're always in touch no matter where you are.",
            image = ImageSource.Remote("http://10.0.2.2/files/feature1.png"),
        ),
        KeyFeature(
            id = Id(2),
            title = "Secure Communication: Your Conversations, Protected",
            description = "Rest easy knowing that your messages are encrypted and fully protected. Our secure communication feature ensures that your private chats stay private, with end-to-end encryption and top-tier security measures.",
            image = ImageSource.Remote("http://10.0.2.2/files/feature2.png"),
        ),
        KeyFeature(
            id = Id(3),
            title = "Enhanced Privacy Control: Full Control at Your Fingertips",
            description = "Take control of your privacy with customizable settings that let you decide who can contact you, when and how. From message read receipts to blocking unwanted contacts, you decide who sees your information.",
            image = ImageSource.Remote("http://10.0.2.2/files/feature3.png"),
        ),
    )
}
