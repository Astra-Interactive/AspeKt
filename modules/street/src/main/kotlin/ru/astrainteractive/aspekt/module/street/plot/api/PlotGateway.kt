package ru.astrainteractive.aspekt.module.street.plot.api

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.street.model.StreetPosition
import ru.astrainteractive.aspekt.module.street.plot.model.PlotLookup

internal interface PlotGateway {
    fun readPlot(town: String, position: StreetPosition): PlotLookup

    fun readPlotMembership(town: String, playerId: PlayerId): Boolean?

    fun addManager(position: StreetPosition, playerId: PlayerId): Boolean
}
