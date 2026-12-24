package ru.astrainteractive.aspekt.module.newbee.event

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.welcomeBack
import ru.astrainteractive.aspekt.core.plugin.util.welcomeOther
import ru.astrainteractive.aspekt.module.newbee.api.NewBeePermission
import ru.astrainteractive.aspekt.module.newbee.model.NewBeeConfiguration
import ru.astrainteractive.aspekt.module.newbee.usecase.RefreshNewBeePermissionsUseCase
import ru.astrainteractive.aspekt.module.newbee.util.isBackAfterDeathGranted
import ru.astrainteractive.aspekt.module.newbee.util.isWelcomeDue
import ru.astrainteractive.aspekt.module.newbee.util.playDuration
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.astralibs.server.util.asKAudience
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class NewBeeEventListener(
    configurationKrate: CachedKrate<NewBeeConfiguration>,
    translationKrate: CachedKrate<PluginTranslation>,
    private val refreshNewBeePermissionsUseCase: RefreshNewBeePermissionsUseCase,
    private val newBeePermission: NewBeePermission
) : EventListener {
    private val configuration by configurationKrate
    private val translation by translationKrate

    private fun sendWelcome(player: Player) {
        val message = if (configuration.isBackAfterDeathGranted) {
            translation.newBee.welcomeBack(configuration.newBeeDuration)
        } else {
            translation.newBee.welcomeOther(configuration.newBeeDuration)
        }
        player.asKAudience().sendMessage(message)
    }

    @EventHandler
    fun onPlayerJoin(e: PlayerJoinEvent) {
        val playDuration = e.player.playDuration
        refreshNewBeePermissionsUseCase.invoke(e.player.uniqueId, playDuration)
        if (configuration.isWelcomeDue(playDuration)) sendWelcome(e.player)
    }

    @EventHandler
    fun onPlayerQuit(e: PlayerQuitEvent) {
        newBeePermission.revoke(e.player.uniqueId)
    }
}
