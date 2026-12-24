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

internal class FreeInmateUseCase(
    private val jailRepository: JailRepository,
    private val platformServer: PlatformServer,
    private val dispatchers: KotlinDispatchers
) : Logger by JUtiltLogger("AspeKt-FreeInmateUseCase") {
    suspend operator fun invoke(inmate: JailInmate): Result<Unit> {
        val result = jailRepository.free(inmate.uuid)
        if (result.isFailure) return result
        val playerUuid = inmate.playerUuid
        if (playerUuid == null) {
            error { "#invoke ${inmate.lastUsername} is freed without a teleport: '${inmate.uuid}' is not a UUID" }
            return result
        }
        val player = platformServer.findOnlinePlayer(playerUuid) ?: return result
        withContext(dispatchers.Main) {
            runCatching { player.teleport(inmate.lastLocation.toKLocation()) }
                .propagateCancellationException()
        }.onFailure { t -> error(t) { "#invoke could not teleport ${inmate.uuid} to ${inmate.lastLocation}" } }
        return result
    }
}
