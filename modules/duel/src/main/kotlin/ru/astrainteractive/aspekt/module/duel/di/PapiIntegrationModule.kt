package ru.astrainteractive.aspekt.module.duel.di

import org.bukkit.Bukkit
import ru.astrainteractive.aspekt.module.duel.integration.papi.api.PlaceholderRegistration
import ru.astrainteractive.aspekt.module.duel.integration.papi.expansion.DuelPlaceholderExpansion
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

internal class PapiIntegrationModule(duelDataModule: DuelDataModule) {
    private val isPapiEnabled: Boolean
        get() = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")

    private val duelPlaceholderExpansion by lazy<PlaceholderRegistration> {
        DuelPlaceholderExpansion(duelDataModule.winRepository)
    }

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            if (isPapiEnabled) duelPlaceholderExpansion.register()
        },
        onDisable = {
            if (isPapiEnabled && duelPlaceholderExpansion.isRegistered()) duelPlaceholderExpansion.unregister()
        }
    )
}
