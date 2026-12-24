@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.chatgame.memory

import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.module.chatgame.model.ChatGame
import ru.astrainteractive.aspekt.module.chatgame.model.ChatGameConfig
import ru.astrainteractive.klibs.kstorage.api.asCachedKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InMemoryChatGameStoreTest {

    private fun buildStore(chatGames: List<ChatGame>): InMemoryChatGameStore {
        val configKrate = DefaultMutableKrate(
            factory = { ChatGameConfig(chatGames = chatGames) },
            loader = { null }
        ).asCachedKrate()
        val translationKrate = DefaultMutableKrate(
            factory = { PluginTranslation() },
            loader = { null }
        ).asCachedKrate()
        return InMemoryChatGameStore(
            chatGameConfigProvider = configKrate,
            riddleGenerator = RiddleGenerator(
                configKrate = configKrate,
                translationKrate = translationKrate
            )
        )
    }

    @Test
    fun GIVEN_only_anagram_without_words_WHEN_next_game_started_THEN_no_game_starts() {
        val store = buildStore(chatGames = listOf(ChatGame.Anagram(words = emptyList())))

        store.startNextGame()

        assertFalse(store.isGameStarted())
    }

    @Test
    fun GIVEN_anagram_with_word_WHEN_next_game_started_THEN_word_is_the_correct_answer() {
        val store = buildStore(chatGames = listOf(ChatGame.Anagram(words = listOf(WORD))))

        store.startNextGame()

        assertTrue(store.isGameStarted())
        assertTrue(store.isAnswerCorrect(WORD))
    }

    private companion object {
        const val WORD = "word"
    }
}
