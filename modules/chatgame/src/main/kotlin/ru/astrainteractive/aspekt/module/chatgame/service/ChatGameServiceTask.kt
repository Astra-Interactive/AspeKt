package ru.astrainteractive.aspekt.module.chatgame.service

import org.bukkit.Bukkit
import ru.astrainteractive.aspekt.module.chatgame.api.ChatGameStore
import ru.astrainteractive.aspekt.module.chatgame.model.ChatGameConfig
import ru.astrainteractive.aspekt.module.chatgame.util.broadcast
import ru.astrainteractive.astralibs.service.ServiceTask
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class ChatGameServiceTask(
    private val chatGameStore: ChatGameStore,
    chatGameConfigKrate: CachedKrate<out ChatGameConfig?>,
) : ServiceTask {
    private val chatGameConfig by chatGameConfigKrate

    override suspend fun execute() {
        if (chatGameConfig == null) return
        chatGameStore.startNextGame()
        val state = chatGameStore.state.value.tryCast<ChatGameStore.State.Started>() ?: return
        Bukkit.getServer().broadcast(state.chatGame.question)
    }
}
