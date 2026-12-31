package ru.astrainteractive.aspekt.module.street.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.job
import kotlinx.serialization.serializer
import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.core.util.readOrCreate
import ru.astrainteractive.aspekt.module.street.command.di.StreetCommandModule
import ru.astrainteractive.aspekt.module.street.model.StreetSettings
import ru.astrainteractive.aspekt.module.street.npc.api.StreetNpcGateway
import ru.astrainteractive.aspekt.module.street.npc.event.StreetNpcsLoadedListener
import ru.astrainteractive.aspekt.module.street.npc.fancynpc.FancyNpcsStreetNpcGateway
import ru.astrainteractive.aspekt.module.street.npc.service.StreetNpcServiceTask
import ru.astrainteractive.aspekt.module.street.npc.usecase.PlaceStreetNpcUseCase
import ru.astrainteractive.aspekt.module.street.npc.usecase.SyncStreetNpcsUseCase
import ru.astrainteractive.aspekt.module.street.plot.api.PlotGateway
import ru.astrainteractive.aspekt.module.street.plot.husktown.HuskTownsPlotGateway
import ru.astrainteractive.aspekt.module.street.plot.usecase.ClaimPlotUseCase
import ru.astrainteractive.aspekt.module.street.util.toUsableSettings
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.service.IntervalService
import ru.astrainteractive.klibs.kstorage.api.asStateFlowKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger

internal class StreetPluginModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule
) {
    private val logger = JUtiltLogger("AspeKt-StreetModule")
    private val moduleIoScope = coreModule.ioScope.coroutineContext.job
        .let(::SupervisorJob)
        .let(coreModule.ioScope.coroutineContext::plus)
        .let(::CoroutineScope)
    private val moduleMainScope = coreModule.mainScope.coroutineContext.job
        .let(::SupervisorJob)
        .let(coreModule.mainScope.coroutineContext::plus)
        .let(::CoroutineScope)

    private val settingsKrate = DefaultMutableKrate<StreetSettings?>(
        factory = { null },
        loader = {
            coreModule.yamlFormat
                .readOrCreate(
                    serializer = serializer<StreetSettings>(),
                    file = coreModule.dataFolder.resolve("street.yml"),
                    factory = ::StreetSettings
                )
                ?.toUsableSettings(logger)
        }
    ).asStateFlowKrate()

    private val plotGateway: PlotGateway = HuskTownsPlotGateway()
    private val npcGateway: StreetNpcGateway = FancyNpcsStreetNpcGateway(
        plugin = bukkitCoreModule.plugin,
        dispatchers = coreModule.dispatchers,
        ioScope = moduleIoScope
    )
    private val syncStreetNpcsUseCase = SyncStreetNpcsUseCase(
        settingsKrate = settingsKrate,
        plotGateway = plotGateway,
        npcGateway = npcGateway,
        platformServer = coreModule.platformServer
    )

    private val streetCommandModule = StreetCommandModule(
        coreModule = coreModule,
        bukkitCoreModule = bukkitCoreModule,
        claimPlotUseCase = ClaimPlotUseCase(settingsKrate = settingsKrate, plotGateway = plotGateway),
        placeStreetNpcUseCase = PlaceStreetNpcUseCase(
            settingsKrate = settingsKrate,
            plotGateway = plotGateway,
            npcGateway = npcGateway
        ),
        npcGateway = npcGateway
    )

    private val streetNpcsLoadedListener = StreetNpcsLoadedListener(
        npcGateway = npcGateway,
        syncStreetNpcsUseCase = syncStreetNpcsUseCase,
        mainScope = moduleMainScope
    )

    private val streetNpcService = IntervalService(
        interval = settingsKrate.cachedStateFlow.mapNotNull { settings -> settings?.checkInterval },
        scope = moduleMainScope,
        logger = JUtiltLogger("AspeKt-StreetNpcService"),
        task = StreetNpcServiceTask(syncStreetNpcsUseCase)
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            streetCommandModule.lifecycle.onEnable()
            streetNpcsLoadedListener.onEnable()
            streetNpcService.onEnable()
        },
        onReload = {
            settingsKrate.getValue()
            streetNpcService.onReload()
        },
        onDisable = {
            streetNpcService.onDisable()
            streetCommandModule.lifecycle.onDisable()
            moduleMainScope.cancel()
            moduleIoScope.cancel()
        }
    )
}
