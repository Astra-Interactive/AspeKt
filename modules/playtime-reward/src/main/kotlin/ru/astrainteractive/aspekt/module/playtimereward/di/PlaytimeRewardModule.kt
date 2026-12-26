@file:OptIn(ExperimentalTime::class)

package ru.astrainteractive.aspekt.module.playtimereward.di

import kotlinx.coroutines.flow.map
import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.core.util.krateOrNullOf
import ru.astrainteractive.aspekt.module.playtimereward.event.PlaytimeRewardEventListener
import ru.astrainteractive.aspekt.module.playtimereward.krate.KratePlaytimeRewardRepository
import ru.astrainteractive.aspekt.module.playtimereward.model.PlaytimeRewardConfiguration
import ru.astrainteractive.aspekt.module.playtimereward.service.PlaytimeServiceTask
import ru.astrainteractive.aspekt.module.playtimereward.usecase.TrackPlaytimeUseCase
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.service.IntervalService
import ru.astrainteractive.klibs.kstorage.api.asStateFlowKrate
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import java.io.File
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class PlaytimeRewardModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule
) {
    private val configKrate = coreModule.yamlFormat
        .krateOrNullOf(file = resolveConfigurationFile(coreModule.dataFolder), factory = ::PlaytimeRewardConfiguration)
        .asStateFlowKrate()

    private val trackPlaytimeUseCase = TrackPlaytimeUseCase(
        clock = Clock.System,
        playtimeRewardRepository = KratePlaytimeRewardRepository(
            tempDataFolder = coreModule.dataFolder
                .resolve(".temp")
                .also(File::mkdirs),
            stringFormat = coreModule.jsonStringFormat,
            clock = Clock.System
        ),
        economyFacade = bukkitCoreModule.currencyEconomyProviderFactory.findDefault(),
        playtimeRewardConfigurationKrate = configKrate,
        pluginTranslationKrate = coreModule.translationKrate
    )

    private val eventListener = PlaytimeRewardEventListener(
        trackPlaytimeUseCase = trackPlaytimeUseCase,
        ioScope = coreModule.ioScope
    )

    @Suppress("TrivialLambdaReference")
    private val expireService = IntervalService(
        interval = configKrate.cachedStateFlow.map { rewardConfiguration ->
            (rewardConfiguration ?: PlaytimeRewardConfiguration()).checkInterval
        },
        scope = coreModule.ioScope,
        logger = JUtiltLogger("PlaytimeRewardService"),
        task = PlaytimeServiceTask(
            trackPlaytimeUseCase = trackPlaytimeUseCase,
            platformServer = coreModule.platformServer
        )
    )

    @Suppress("TrivialLambdaReference")
    val lifecycle: Lifecycle by lazy {
        Lifecycle.Lambda(
            onEnable = {
                eventListener.onEnable(bukkitCoreModule.plugin)
                expireService.onEnable()
            },
            onDisable = {
                expireService.onDisable()
                eventListener.onDisable()
            },
            onReload = {
                configKrate.getValue()
            }
        )
    }

    companion object {
        fun resolveConfigurationFile(dataFolder: File): File = dataFolder.resolve("playtime_reward.yml")
    }
}
