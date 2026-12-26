package ru.astrainteractive.aspekt.module.chatgame.memory

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.astrainteractive.aspekt.module.chatgame.api.ChatGameStore
import ru.astrainteractive.aspekt.module.chatgame.model.ChatGameConfig
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class InMemoryChatGameStore(
    chatGameConfigProvider: CachedKrate<out ChatGameConfig?>,
    private val riddleGenerator: RiddleGenerator
) : ChatGameStore, Logger by JUtiltLogger("ChatGameStore") {
    private val chatGameConfig by chatGameConfigProvider

    private val _state = MutableStateFlow<ChatGameStore.State>(ChatGameStore.State.Pending)
    override val state: StateFlow<ChatGameStore.State> = _state.asStateFlow()

    override fun endCurrentGame() {
        _state.value = ChatGameStore.State.Pending
    }

    override fun startNextGame() {
        val nextGame = chatGameConfig?.chatGames?.randomOrNull() ?: run {
            error { "#startNextGame could not start chat game" }
            return
        }
        val game = riddleGenerator.generate(nextGame) ?: run {
            error { "#startNextGame could not start ${nextGame::class.simpleName}: the config gives it no words" }
            return
        }
        _state.value = ChatGameStore.State.Started(game)
    }

    override fun isAnswerCorrect(answer: String): Boolean {
        val currentGame = state.value.tryCast<ChatGameStore.State.Started>() ?: return false
        return currentGame.chatGame.answers.any { correctAnswer -> correctAnswer.equals(answer, true) }
    }

    override fun isGameStarted(): Boolean {
        return state.value is ChatGameStore.State.Started
    }
}
