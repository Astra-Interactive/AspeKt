package ru.astrainteractive.aspekt.module.economy.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.economy.command.di.EconomyCommandModule
import ru.astrainteractive.aspekt.module.economy.config.di.EconomyConfigModule
import ru.astrainteractive.aspekt.module.economy.database.di.EconomyDatabaseModule
import ru.astrainteractive.aspekt.module.economy.integration.papi.di.PapiIntegrationModule
import ru.astrainteractive.aspekt.module.economy.service.di.EconomyServiceModule
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.lifecycle.asLifecycle
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

class EconomyModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule
) : Logger by JUtiltLogger("EconomyModule") {

    private val economyConfigModule = EconomyConfigModule(coreModule = coreModule)

    private val databaseModule = EconomyDatabaseModule(
        dbConfig = economyConfigModule.dbConfigKrate,
        ioScope = coreModule.ioScope,
        dispatchers = coreModule.dispatchers
    )

    private val commandModule = EconomyCommandModule(
        coreModule = coreModule,
        databaseModule = databaseModule,
        bukkitCoreModule = bukkitCoreModule
    )

    private val papiIntegrationModule: PapiIntegrationModule = PapiIntegrationModule(
        databaseModule = databaseModule,
        coreModule = coreModule,
        pluginStatusProvider = bukkitCoreModule.pluginStatusProvider
    )

    private val serviceModule = EconomyServiceModule(
        economyConfigModule = economyConfigModule,
        databaseModule = databaseModule,
        dispatchers = coreModule.dispatchers,
        bukkitCoreModule = bukkitCoreModule
    )

    private val composite: Lifecycle = listOf(
        economyConfigModule.lifecycle,
        databaseModule.lifecycle,
        commandModule.lifecycle,
        papiIntegrationModule.lifecycle,
        serviceModule.lifecycle
    ).asLifecycle(logger = this)

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = { composite.onEnable() },
        onReload = {
            composite.onReload()
            error { "#onReload - reload of economy module may break everything! Consider full server reload." }
        },
        onDisable = { composite.onDisable() }
    )
}
