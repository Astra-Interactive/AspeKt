package ru.astrainteractive.aspekt.module.rtp.api.command

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.lowTickTime
import ru.astrainteractive.aspekt.module.rtp.api.api.RtpSearchResult
import ru.astrainteractive.aspekt.module.rtp.api.api.SafeLocationProvider
import ru.astrainteractive.aspekt.module.rtp.api.model.RtpConfig
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers

internal class RtpCommandExecutor(
    private val ioScope: CoroutineScope,
    private val safeLocationProvider: SafeLocationProvider,
    private val dispatchers: KotlinDispatchers,
    translationKrate: CachedKrate<PluginTranslation>,
    rtpConfigKrate: CachedKrate<RtpConfig>,
) {
    private val translation by translationKrate
    private val rtpConfig by rtpConfigKrate

    fun execute(input: RtpCommand) {
        ioScope.launch {
            val player = input.player
            if (safeLocationProvider.countJobs() >= rtpConfig.maxSearchJobs) {
                player.sendMessage(translation.rtp.maxJobs)
                return@launch
            }
            if (safeLocationProvider.isActive(player.uuid)) return@launch
            @Suppress("MagicNumber")
            if (input.ticksPerSecond < 18) {
                player.sendMessage(translation.rtp.lowTickTime(input.ticksPerSecond))
                return@launch
            }
            if (safeLocationProvider.hasTimeout(player.uuid)) {
                player.sendMessage(translation.rtp.timeout)
                return@launch
            }
            player.sendMessage(translation.rtp.searching)
            when (val result = safeLocationProvider.searchLocation(this@launch, player.uuid)) {
                is RtpSearchResult.Success -> {
                    player.sendMessage(translation.rtp.foundPlace)
                    withContext(dispatchers.Main) {
                        player.teleport(result.location)
                    }
                }

                RtpSearchResult.MaxRetriesReached -> {
                    player.sendMessage(translation.rtp.maxRetries)
                }

                RtpSearchResult.NotFound -> {
                    player.sendMessage(translation.rtp.notFoundPlace)
                }
            }
        }
    }
}
