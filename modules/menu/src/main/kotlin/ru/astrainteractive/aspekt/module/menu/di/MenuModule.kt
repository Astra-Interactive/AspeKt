package ru.astrainteractive.aspekt.module.menu.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.menu.command.di.MenuCommandModule
import ru.astrainteractive.aspekt.module.menu.file.readMenuModels
import ru.astrainteractive.aspekt.module.menu.item.di.MenuItemModule
import ru.astrainteractive.aspekt.module.menu.router.api.MenuRouter
import ru.astrainteractive.aspekt.module.menu.router.bukkit.BukkitMenuRouter
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.klibs.kstorage.api.asCachedKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger

class MenuModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule
) {
    private val menuModels = DefaultMutableKrate(
        loader = {
            readMenuModels(
                dataFolder = bukkitCoreModule.plugin.dataFolder,
                yamlFormat = coreModule.yamlFormat,
                logger = JUtiltLogger("AspeKt-MenuModule")
            )
        },
        factory = { emptyList() }
    ).asCachedKrate()

    private val menuItemModule = MenuItemModule()

    private val menuRouter: MenuRouter = BukkitMenuRouter(
        coreModule = coreModule,
        bukkitCoreModule = bukkitCoreModule,
        menuItemStackResolver = menuItemModule.menuItemStackResolver
    )

    private val menuCommandModule = MenuCommandModule(
        coreModule = coreModule,
        bukkitCoreModule = bukkitCoreModule,
        menuRouter = menuRouter,
        menuModelsKrate = menuModels
    )

    @Suppress("TrivialLambdaReference")
    val lifecycle: Lifecycle by lazy {
        Lifecycle.Lambda(
            onEnable = {
                menuCommandModule.lifecycle.onEnable()
            },
            onReload = {
                menuModels.getValue()
            },
            onDisable = {
                menuCommandModule.lifecycle.onDisable()
            }
        )
    }
}
