package ru.astrainteractive.aspekt.module.economy.integration.papi.di

import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.economy.database.di.EconomyDatabaseModule
import ru.astrainteractive.aspekt.module.economy.integration.papi.expansion.EconomyPlaceholderExtension
import ru.astrainteractive.astralibs.expansion.PlaceholderExpansionFacade
import ru.astrainteractive.astralibs.expansion.asLifecycle
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.server.plugin.PluginStatusProvider

internal class PapiIntegrationModule(
    databaseModule: EconomyDatabaseModule,
    coreModule: CoreModule,
    pluginStatusProvider: PluginStatusProvider
) {
    private val economyPlaceholderExtension: PlaceholderExpansionFacade = object : PlaceholderExpansionFacade {
        private val delegate by lazy {
            EconomyPlaceholderExtension(repository = databaseModule.economyRepository, scope = coreModule.ioScope)
        }

        override fun isRegistered(): Boolean = delegate.isRegistered()

        override fun register(): Boolean = delegate.register()

        override fun unregister(): Boolean = delegate.unregister()
    }

    val lifecycle: Lifecycle = economyPlaceholderExtension.asLifecycle(pluginStatusProvider)
}
