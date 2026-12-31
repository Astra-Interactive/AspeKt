package ru.astrainteractive.aspekt.module.street.npc.usecase

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.street.model.StreetPosition
import ru.astrainteractive.aspekt.module.street.model.StreetSettings
import ru.astrainteractive.aspekt.module.street.npc.api.StreetNpcGateway
import ru.astrainteractive.aspekt.module.street.npc.model.PlaceNpcResult
import ru.astrainteractive.aspekt.module.street.npc.model.StreetNpc
import ru.astrainteractive.aspekt.module.street.npc.model.StreetNpcKind
import ru.astrainteractive.aspekt.module.street.npc.util.renderCommand
import ru.astrainteractive.aspekt.module.street.npc.util.selectNpcSettings
import ru.astrainteractive.aspekt.module.street.plot.api.PlotGateway
import ru.astrainteractive.aspekt.module.street.plot.model.PlotLookup
import ru.astrainteractive.klibs.kstorage.api.CachedKrate

internal class PlaceStreetNpcUseCase(
    private val settingsKrate: CachedKrate<StreetSettings?>,
    private val plotGateway: PlotGateway,
    private val npcGateway: StreetNpcGateway
) {
    private fun save(
        npcSettings: StreetSettings.Npc,
        ownerId: PlayerId,
        ownerName: String,
        kind: StreetNpcKind,
        position: StreetPosition
    ): PlaceNpcResult {
        val command = npcSettings.renderCommand(ownerName) ?: return PlaceNpcResult.UNSAFE_OWNER_NAME
        val npc = StreetNpc(
            ownerId = ownerId,
            kind = kind,
            position = position,
            label = npcSettings.name,
            command = command
        )
        return when {
            npcGateway.exists(ownerId, kind) -> if (npcGateway.update(npc)) {
                PlaceNpcResult.MOVED
            } else {
                PlaceNpcResult.FAILED
            }

            npcGateway.spawn(npc, ownerName) -> PlaceNpcResult.PLACED
            else -> PlaceNpcResult.FAILED
        }
    }

    operator fun invoke(
        ownerId: PlayerId,
        ownerName: String,
        kind: StreetNpcKind,
        position: StreetPosition
    ): PlaceNpcResult {
        val settings = settingsKrate.cachedValue ?: return PlaceNpcResult.UNAVAILABLE
        if (!npcGateway.isReady()) return PlaceNpcResult.NPCS_LOADING
        return when (val lookup = plotGateway.readPlot(settings.town, position)) {
            PlotLookup.NotReady -> PlaceNpcResult.UNAVAILABLE
            PlotLookup.NoPlot, PlotLookup.OtherTown -> PlaceNpcResult.NOT_OWN_PLOT
            is PlotLookup.Plot -> if (ownerId in lookup.managers) {
                save(
                    npcSettings = selectNpcSettings(settings, kind),
                    ownerId = ownerId,
                    ownerName = ownerName,
                    kind = kind,
                    position = position
                )
            } else {
                PlaceNpcResult.NOT_OWN_PLOT
            }
        }
    }
}
