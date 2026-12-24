package ru.astrainteractive.aspekt.module.chatgame.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.astralibs.localization.text.LocalizedText

@Serializable
@SerialName("CHAT_GAME")
internal sealed interface ChatGame {
    val reward: Reward?

    @SerialName("RIDDLE")
    @Serializable
    class Riddle(
        @SerialName("question")
        val question: LocalizedText,
        @SerialName("answer")
        val answer: String,
        @SerialName("reward")
        override val reward: Reward? = null
    ) : ChatGame

    @SerialName("SUM_OF_TWO")
    @Serializable
    class SumOfTwo(
        @SerialName("reward")
        override val reward: Reward? = null
    ) : ChatGame

    @SerialName("TIMES_OF_TWO")
    @Serializable
    class TimesOfTwo(
        @SerialName("reward")
        override val reward: Reward? = null
    ) : ChatGame

    @SerialName("EQUATION_EASY")
    @Serializable
    class EquationEasy(
        @SerialName("reward")
        override val reward: Reward? = null
    ) : ChatGame

    @SerialName("EQUATION_QUADRATIC")
    @Serializable
    class QuadraticEquation(
        @SerialName("reward")
        override val reward: Reward? = null
    ) : ChatGame

    @SerialName("ANAGRAM")
    @Serializable
    class Anagram(
        @SerialName("words")
        val words: List<String>,
        @SerialName("reward")
        override val reward: Reward? = null
    ) : ChatGame
}
