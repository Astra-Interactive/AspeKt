package ru.astrainteractive.aspekt.module.duel.di

import ru.astrainteractive.aspekt.module.duel.integration.papi.expansion.DuelPlaceholderExpansion
import ru.astrainteractive.astralibs.expansion.PlaceholderExpansionFacade
import ru.astrainteractive.astralibs.expansion.asLifecycle
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.server.plugin.PluginStatusProvider

internal class PapiIntegrationModule(
    duelDataModule: DuelDataModule,
    pluginStatusProvider: PluginStatusProvider
) {
    private val duelPlaceholderExpansion: PlaceholderExpansionFacade = object : PlaceholderExpansionFacade {
        private val delegate by lazy {
            DuelPlaceholderExpansion(duelDataModule.winRepository)
        }

        override fun isRegistered(): Boolean = delegate.isRegistered()

        override fun register(): Boolean = delegate.register()

        override fun unregister(): Boolean = delegate.unregister()
    }

    val lifecycle: Lifecycle = duelPlaceholderExpansion.asLifecycle(pluginStatusProvider)
}
