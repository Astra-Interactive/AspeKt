package ru.astrainteractive.aspekt.module.chatgame.memory

import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.solveAnagram
import ru.astrainteractive.aspekt.module.chatgame.model.ChatGame
import ru.astrainteractive.aspekt.module.chatgame.model.ChatGameConfig
import ru.astrainteractive.aspekt.module.chatgame.model.ChatGameData
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import kotlin.random.Random

internal class AnagramRiddleGenerator(
    configKrate: CachedKrate<out ChatGameConfig?>,
    translationKrate: CachedKrate<PluginTranslation>
) {
    private val config by configKrate
    private val translation by translationKrate

    private var lastAnagramIndex = Random.nextInt(0, Int.MAX_VALUE)
        get() {
            if (field >= Int.MAX_VALUE) field = 0
            return field
        }

    fun generate(instance: ChatGame.Anagram): ChatGameData? {
        val defaultReward = config?.defaultReward ?: return null
        if (instance.words.isEmpty()) return null
        val word = instance.words[++lastAnagramIndex % instance.words.size]
        val anagram: String = buildString { word.indices.shuffled().forEach { i -> this.append(word[i]) } }
        return ChatGameData(
            question = translation.chatGame.solveAnagram(anagram),
            answers = listOf(word),
            reward = instance.reward ?: defaultReward
        )
    }
}
