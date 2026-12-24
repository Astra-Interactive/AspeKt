package ru.astrainteractive.aspekt.module.newbee.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.newbee.bukkit.LuckPermsNewBeePermission
import ru.astrainteractive.aspekt.module.newbee.event.NewBeeEventListener
import ru.astrainteractive.aspekt.module.newbee.krate.NewBeeConfigurationKrate
import ru.astrainteractive.aspekt.module.newbee.usecase.RefreshNewBeePermissionsUseCase
import ru.astrainteractive.aspekt.module.newbee.util.playDuration
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.server.permission.LuckPermsProvider
import java.io.File

class NewBeeModule(
    coreModule: CoreModule,
    private val bukkitCoreModule: BukkitCoreModule
) {
    private val configurationKrate = NewBeeConfigurationKrate(
        file = resolveConfigurationFile(coreModule.dataFolder),
        stringFormat = coreModule.yamlFormat
    )

    private val newBeePermission = LuckPermsNewBeePermission(luckPermsProvider = LuckPermsProvider.Default)

    private val refreshNewBeePermissionsUseCase = RefreshNewBeePermissionsUseCase(
        configurationKrate = configurationKrate,
        newBeePermission = newBeePermission
    )

    private val newBeeEventListener = NewBeeEventListener(
        configurationKrate = configurationKrate,
        translationKrate = coreModule.translationKrate,
        mainScope = coreModule.mainScope,
        plugin = bukkitCoreModule.plugin,
        refreshNewBeePermissionsUseCase = refreshNewBeePermissionsUseCase,
        newBeePermission = newBeePermission
    )

    @Suppress("TrivialLambdaReference")
    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            newBeePermission.revokeAll()
            newBeeEventListener.onEnable()
            refreshOnlinePlayers()
        },
        onReload = {
            configurationKrate.getValue()
            refreshOnlinePlayers()
        },
        onDisable = {
            newBeeEventListener.onDisable()
            newBeePermission.revokeAll()
        }
    )

    private fun refreshOnlinePlayers() {
        bukkitCoreModule.plugin.server.onlinePlayers.forEach { player ->
            refreshNewBeePermissionsUseCase.invoke(player.uniqueId, player.playDuration)
        }
    }

    companion object {
        fun resolveConfigurationFile(dataFolder: File): File = dataFolder.resolve("newbee.yml")
    }
}
