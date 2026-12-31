package ru.astrainteractive.aspekt.module.street.npc.usecase

import ru.astrainteractive.aspekt.module.street.model.StreetSettings
import ru.astrainteractive.aspekt.module.street.npc.api.StreetNpcGateway
import ru.astrainteractive.aspekt.module.street.npc.util.renderCommand
import ru.astrainteractive.aspekt.module.street.npc.util.selectNpcSettings
import ru.astrainteractive.aspekt.module.street.plot.api.PlotGateway
import ru.astrainteractive.aspekt.module.street.plot.model.PlotLookup
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.klibs.kstorage.api.CachedKrate

internal class SyncStreetNpcsUseCase(
    private val settingsKrate: CachedKrate<StreetSettings?>,
    private val plotGateway: PlotGateway,
    private val npcGateway: StreetNpcGateway,
    private val platformServer: PlatformServer
) {
    operator fun invoke() {
        val settings = settingsKrate.cachedValue ?: return
        if (!npcGateway.isReady()) return
        npcGateway.findAll().forEach { npc ->
            val lookup = plotGateway.readPlot(settings.town, npc.position)
            val isOwned = lookup is PlotLookup.Plot && npc.ownerId in lookup.managers
            when {
                lookup is PlotLookup.NotReady -> Unit
                !isOwned -> npcGateway.remove(npc.ownerId, npc.kind)
                else -> {
                    val actualSettings = selectNpcSettings(settings, npc.kind)
                    val ownerName = platformServer.findOfflinePlayer(npc.ownerId.uuid)?.name
                    val command = ownerName?.let(actualSettings::renderCommand)
                    val actual = npc.copy(label = actualSettings.name, command = command ?: npc.command)
                    if (actual != npc) npcGateway.update(actual)
                }
            }
        }
    }
}
