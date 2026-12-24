package ru.astrainteractive.aspekt.module.jail.usecase

import kotlinx.coroutines.withContext
import ru.astrainteractive.aspekt.module.jail.api.JailRepository
import ru.astrainteractive.aspekt.module.jail.model.JailInmate
import ru.astrainteractive.aspekt.module.jail.util.playerUuid
import ru.astrainteractive.aspekt.module.jail.util.toKLocation
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.klibs.mikro.core.coroutines.propagateCancellationException
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class TeleportInmateToJailUseCase(
    private val jailRepository: JailRepository,
    private val platformServer: PlatformServer,
    private val dispatchers: KotlinDispatchers
) : Logger by JUtiltLogger("AspeKt-TeleportInmateToJailUseCase") {
    suspend operator fun invoke(inmate: JailInmate) {
        val jail = jailRepository.findJail(inmate.jailName)
            .onFailure { throwable -> error(throwable) { "#invoke could not find jail ${inmate.jailName}" } }
            .getOrNull()
            ?: return
        val player = inmate.playerUuid?.let(platformServer::findOnlinePlayer)
        if (player == null) {
            error { "#invoke could not find player ${inmate.uuid}" }
            return
        }
        withContext(dispatchers.Main) {
            runCatching { player.teleport(jail.location.toKLocation()) }
                .propagateCancellationException()
        }.onFailure { t -> error(t) { "#invoke could not teleport ${inmate.uuid} to $jail" } }
    }
}
