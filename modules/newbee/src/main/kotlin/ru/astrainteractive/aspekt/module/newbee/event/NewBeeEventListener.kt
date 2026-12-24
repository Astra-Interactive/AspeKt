package ru.astrainteractive.aspekt.module.newbee.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.job
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.welcomeBack
import ru.astrainteractive.aspekt.core.plugin.util.welcomeOther
import ru.astrainteractive.aspekt.module.newbee.api.NewBeePermission
import ru.astrainteractive.aspekt.module.newbee.model.NewBeeConfiguration
import ru.astrainteractive.aspekt.module.newbee.usecase.RefreshNewBeePermissionsUseCase
import ru.astrainteractive.aspekt.module.newbee.util.isBackAfterDeathGranted
import ru.astrainteractive.aspekt.module.newbee.util.playDuration
import ru.astrainteractive.astralibs.event.flowEvent
import ru.astrainteractive.astralibs.server.util.asKAudience
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class NewBeeEventListener(
    configurationKrate: CachedKrate<NewBeeConfiguration>,
    translationKrate: CachedKrate<PluginTranslation>,
    mainScope: CoroutineScope,
    private val plugin: Plugin,
    private val refreshNewBeePermissionsUseCase: RefreshNewBeePermissionsUseCase,
    private val newBeePermission: NewBeePermission
) : Logger by JUtiltLogger("AspeKt-NewBeeEventListener") {
    private val configuration by configurationKrate
    private val translation by translationKrate
    private val listenerScope = mainScope.coroutineContext.job
        .let(::SupervisorJob)
        .let(mainScope.coroutineContext::plus)
        .let(::CoroutineScope)

    private fun sendWelcome(player: Player) {
        val message = if (configuration.isBackAfterDeathGranted) {
            translation.newBee.welcomeBack(configuration.newBeeDuration)
        } else {
            translation.newBee.welcomeOther(configuration.newBeeDuration)
        }
        player.asKAudience().sendMessage(message)
    }

    private fun onPlayerJoin(player: Player) {
        val isGranted = refreshNewBeePermissionsUseCase.invoke(player.uniqueId, player.playDuration)
        if (isGranted && configuration.isJoinMessageEnabled) sendWelcome(player)
    }

    private fun updatePermissions(event: Event) {
        when (event) {
            is PlayerJoinEvent -> onPlayerJoin(event.player)
            is PlayerQuitEvent -> newBeePermission.revoke(event.player.uniqueId)
        }
    }

    fun onEnable() {
        merge(flowEvent<PlayerJoinEvent>(plugin), flowEvent<PlayerQuitEvent>(plugin))
            .onEach { event ->
                runCatching { updatePermissions(event) }
                    .onFailure { t -> error(t) { "Permissions of a new player are not updated on ${event.eventName}" } }
            }
            .launchIn(listenerScope)
    }

    fun onDisable() {
        listenerScope.cancel()
    }
}
