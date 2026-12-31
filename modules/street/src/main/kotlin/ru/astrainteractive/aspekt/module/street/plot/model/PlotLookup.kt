package ru.astrainteractive.aspekt.module.street.plot.model

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal sealed interface PlotLookup {
    data object NotReady : PlotLookup

    data object NoPlot : PlotLookup

    data object OtherTown : PlotLookup

    data class Plot(val members: Set<PlayerId>, val managers: Set<PlayerId>) : PlotLookup
}
