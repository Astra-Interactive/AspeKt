package ru.astrainteractive.aspekt.module.street.plot.usecase

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.street.model.StreetPosition
import ru.astrainteractive.aspekt.module.street.model.StreetSettings
import ru.astrainteractive.aspekt.module.street.plot.api.PlotGateway
import ru.astrainteractive.aspekt.module.street.plot.model.ClaimPlotResult
import ru.astrainteractive.aspekt.module.street.plot.model.PlotLookup
import ru.astrainteractive.klibs.kstorage.api.CachedKrate

internal class ClaimPlotUseCase(
    private val settingsKrate: CachedKrate<StreetSettings?>,
    private val plotGateway: PlotGateway
) {
    operator fun invoke(playerId: PlayerId, position: StreetPosition): ClaimPlotResult {
        val town = settingsKrate.cachedValue?.town ?: return ClaimPlotResult.UNAVAILABLE
        return when (val lookup = plotGateway.readPlot(town, position)) {
            PlotLookup.NotReady -> ClaimPlotResult.UNAVAILABLE
            PlotLookup.NoPlot -> ClaimPlotResult.NOT_A_PLOT
            PlotLookup.OtherTown -> ClaimPlotResult.OTHER_TOWN
            is PlotLookup.Plot -> when {
                playerId in lookup.members -> ClaimPlotResult.ALREADY_HAS_PLOT
                lookup.members.isNotEmpty() -> ClaimPlotResult.OCCUPIED
                else -> when (plotGateway.readPlotMembership(town, playerId)) {
                    null -> ClaimPlotResult.UNAVAILABLE
                    true -> ClaimPlotResult.ALREADY_HAS_PLOT
                    false -> if (plotGateway.addManager(position, playerId)) {
                        ClaimPlotResult.CLAIMED
                    } else {
                        ClaimPlotResult.UNAVAILABLE
                    }
                }
            }
        }
    }
}
