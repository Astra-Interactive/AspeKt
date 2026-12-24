package ru.astrainteractive.aspekt.module.chatgame.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Serializable
internal data class ChatGameConfig(
    @SerialName("is_enabled")
    val isEnabled: Boolean = false,
    @SerialName("chat_games")
    val chatGames: List<ChatGame> = listOf(
        ChatGame.Riddle(question = LocalizedText.shared("Висит груша нельзя скушать"), answer = "Лампа"),
        ChatGame.SumOfTwo(),
        ChatGame.TimesOfTwo(),
        ChatGame.EquationEasy(),
    ),
    @SerialName("timer")
    val timer: Timer = Timer(),
    @Suppress("MagicNumber")
    @SerialName("defaultReward")
    val defaultReward: Reward = Reward.Money(0.0, 100.0),
) {
    @Serializable
    data class Timer(
        @SerialName("initialDelaySeconds")
        val initialDelaySeconds: Long = 10.seconds.inWholeSeconds,
        @SerialName("delaySeconds")
        val delaySeconds: Long = 5.minutes.inWholeSeconds
    ) {
        val initialDelay: Duration
            get() = initialDelaySeconds.seconds
        val delay: Duration
            get() = delaySeconds.seconds
    }
}
