package ru.astrainteractive.aspekt.module.claims.neoforge.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.claims.api.command.di.ClaimCommandModule
import ru.astrainteractive.aspekt.module.claims.api.di.ClaimModule
import ru.astrainteractive.aspekt.module.claims.neoforge.chunk.NeoForgeChunkProvider
import ru.astrainteractive.aspekt.module.claims.neoforge.event.ForgeClaimEvent
import ru.astrainteractive.astralibs.command.api.registrar.CommandRegistrarContext
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

class NeoForgeClaimModule(
    commandRegistrarContext: CommandRegistrarContext,
    coreModule: CoreModule
) {
    private val moduleMainScope = CoroutineScope(coreModule.dispatchers.Main + SupervisorJob())

    private val claimModule = ClaimModule(
        stringFormat = coreModule.jsonStringFormat,
        dataFolder = coreModule.dataFolder,
        ioScope = coreModule.ioScope,
        dispatchers = coreModule.dispatchers,
        translationKrate = coreModule.translationKrate
    )

    @Suppress("UnusedPrivateProperty")
    private val forgeClaimEvent = ForgeClaimEvent(
        translationKrate = coreModule.translationKrate,
        checkChunkActionUseCase = claimModule.checkChunkActionUseCase,
        mainScope = moduleMainScope
    )

    private val claimCommandModule = ClaimCommandModule(
        claimModule = claimModule,
        commandRegistrarContext = commandRegistrarContext,
        coreModule = coreModule,
        chunkProvider = NeoForgeChunkProvider()
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            claimModule.lifecycle.onEnable()
            claimCommandModule.lifecycle.onEnable()
        },
        onDisable = {
            claimCommandModule.lifecycle.onDisable()
            moduleMainScope.cancel()
            claimModule.lifecycle.onDisable()
        }
    )
}
