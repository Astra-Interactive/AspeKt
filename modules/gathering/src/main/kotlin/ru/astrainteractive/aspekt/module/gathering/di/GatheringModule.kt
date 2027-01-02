package ru.astrainteractive.aspekt.module.gathering.di

import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.serialization.serializer
import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.core.util.readOrCreate
import ru.astrainteractive.aspekt.module.gathering.api.GatheringBarDisplay
import ru.astrainteractive.aspekt.module.gathering.api.GatheringNotifier
import ru.astrainteractive.aspekt.module.gathering.api.GatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.bukkit.BukkitGatheringBarDisplay
import ru.astrainteractive.aspekt.module.gathering.bukkit.BukkitGatheringNotifier
import ru.astrainteractive.aspekt.module.gathering.command.di.GatheringCommandModule
import ru.astrainteractive.aspekt.module.gathering.event.GatheringListener
import ru.astrainteractive.aspekt.module.gathering.file.FileGatheringStateRepository
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.service.GatheringServiceTask
import ru.astrainteractive.aspekt.module.gathering.usecase.AdvanceGatheringUseCase
import ru.astrainteractive.aspekt.module.gathering.usecase.FindGatheringStatusUseCase
import ru.astrainteractive.aspekt.module.gathering.usecase.StartGatheringUseCase
import ru.astrainteractive.aspekt.module.gathering.usecase.StopGatheringUseCase
import ru.astrainteractive.aspekt.module.gathering.util.toUsableSettings
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.service.IntervalService
import ru.astrainteractive.klibs.kstorage.api.asStateFlowKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import java.io.File
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

class GatheringModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule
) {
    private val logger = JUtiltLogger("AspeKt-GatheringModule")
    private val settingsKrate = DefaultMutableKrate<GatheringSettings?>(
        factory = { null },
        loader = {
            coreModule.yamlFormat
                .readOrCreate(
                    serializer = serializer<GatheringSettings>(),
                    file = resolveConfigurationFile(coreModule.dataFolder),
                    factory = ::GatheringSettings
                )
                ?.toUsableSettings(now = Clock.System.now(), logger = logger)
        }
    ).asStateFlowKrate()

    private val stateRepository: GatheringStateRepository = FileGatheringStateRepository(
        file = coreModule.dataFolder.resolve(".temp").resolve("gathering.json"),
        jsonFormat = coreModule.jsonStringFormat
    )
    private val notifier: GatheringNotifier = BukkitGatheringNotifier(
        translationKrate = coreModule.translationKrate,
        settingsKrate = settingsKrate,
        platformServer = coreModule.platformServer,
        dispatchers = coreModule.dispatchers
    )
    private val barDisplay: GatheringBarDisplay = BukkitGatheringBarDisplay(coreModule.dispatchers)
    private val mutex = Mutex()

    private val gatheringCommandModule = GatheringCommandModule(
        coreModule = coreModule,
        bukkitCoreModule = bukkitCoreModule,
        settingsKrate = settingsKrate,
        findGatheringStatusUseCase = FindGatheringStatusUseCase(
            settingsKrate = settingsKrate,
            stateRepository = stateRepository,
            clock = Clock.System,
            mutex = mutex
        ),
        startGatheringUseCase = StartGatheringUseCase(
            settingsKrate = settingsKrate,
            stateRepository = stateRepository,
            notifier = notifier,
            barDisplay = barDisplay,
            clock = Clock.System,
            mutex = mutex
        ),
        stopGatheringUseCase = StopGatheringUseCase(
            settingsKrate = settingsKrate,
            stateRepository = stateRepository,
            notifier = notifier,
            barDisplay = barDisplay,
            clock = Clock.System,
            mutex = mutex
        )
    )

    private val gatheringService = IntervalService(
        interval = settingsKrate.cachedStateFlow.map { settings -> settings?.tickInterval ?: PAUSED_TICK_INTERVAL },
        scope = coreModule.ioScope,
        logger = JUtiltLogger("AspeKt-GatheringService"),
        task = GatheringServiceTask(
            advanceGatheringUseCase = AdvanceGatheringUseCase(
                settingsKrate = settingsKrate,
                stateRepository = stateRepository,
                notifier = notifier,
                barDisplay = barDisplay,
                clock = Clock.System,
                mutex = mutex
            )
        )
    )

    private val gatheringListener = GatheringListener(
        plugin = bukkitCoreModule.plugin,
        barDisplay = barDisplay,
        mainScope = coreModule.mainScope
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            gatheringListener.onEnable()
            gatheringCommandModule.lifecycle.onEnable()
            gatheringService.onEnable()
        },
        onReload = {
            settingsKrate.getValue()
        },
        onDisable = {
            gatheringService.onDisable()
            gatheringCommandModule.lifecycle.onDisable()
            gatheringListener.onDisable()
            barDisplay.clear()
        }
    )

    companion object {
        private val PAUSED_TICK_INTERVAL = 1.seconds

        fun resolveConfigurationFile(dataFolder: File): File = dataFolder.resolve("gathering.yml")
    }
}
