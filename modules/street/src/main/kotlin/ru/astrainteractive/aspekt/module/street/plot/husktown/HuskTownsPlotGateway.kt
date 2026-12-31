package ru.astrainteractive.aspekt.module.street.plot.husktown

import net.william278.husktowns.api.BukkitHuskTownsAPI
import net.william278.husktowns.claim.Claim
import net.william278.husktowns.claim.TownClaim
import net.william278.husktowns.town.Town
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.street.model.StreetPosition
import ru.astrainteractive.aspekt.module.street.plot.api.PlotGateway
import ru.astrainteractive.aspekt.module.street.plot.model.PlotLookup
import ru.astrainteractive.aspekt.module.street.util.toLocation
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.jvm.optionals.getOrNull

internal class HuskTownsPlotGateway :
    PlotGateway,
    Logger by JUtiltLogger("AspeKt-HuskTownsPlotGateway") {

    private fun findTown(api: BukkitHuskTownsAPI, name: String): Town? {
        if (!api.isLoaded) return null
        return api.getTown(name).getOrNull()
    }

    private fun toPlotLookup(streetTown: Town, townClaim: TownClaim?): PlotLookup {
        if (townClaim == null) return PlotLookup.NoPlot
        if (townClaim.town.id != streetTown.id) return PlotLookup.OtherTown
        val claim = townClaim.claim
        if (claim.type != Claim.Type.PLOT) return PlotLookup.NoPlot
        val members = claim.plotMembers.toSet()
        val managers = members.filter(claim::isPlotManager)
        return PlotLookup.Plot(members = members.map(::PlayerId).toSet(), managers = managers.map(::PlayerId).toSet())
    }

    override fun readPlot(town: String, position: StreetPosition): PlotLookup {
        return runCatching {
            val api = BukkitHuskTownsAPI.getInstance()
            val streetTown = findTown(api, town)
            val location = position.toLocation()
            if (streetTown == null || location == null) {
                PlotLookup.NotReady
            } else {
                toPlotLookup(streetTown, api.getClaimAt(location).getOrNull())
            }
        }
            .onFailure { t -> error(t) { "Could not read a plot from HuskTowns" } }
            .getOrDefault(PlotLookup.NotReady)
    }

    override fun readPlotMembership(town: String, playerId: PlayerId): Boolean? {
        return runCatching {
            val api = BukkitHuskTownsAPI.getInstance()
            findTown(api, town)?.let { streetTown ->
                api.claimWorlds
                    .flatMap { claimWorld -> claimWorld.claims[streetTown.id].orEmpty() }
                    .any { claim -> claim.type == Claim.Type.PLOT && playerId.uuid in claim.plotMembers }
            }
        }
            .onFailure { t -> error(t) { "Could not read the plots of a player from HuskTowns" } }
            .getOrNull()
    }

    override fun addManager(position: StreetPosition, playerId: PlayerId): Boolean {
        return runCatching {
            var isAdded = false
            position.toLocation()?.let { location ->
                BukkitHuskTownsAPI.getInstance().editClaimAt(location) { townClaim ->
                    townClaim.claim.setPlotMember(playerId.uuid, true)
                    isAdded = true
                }
            }
            isAdded
        }
            .onFailure { t -> error(t) { "Could not give a plot to a player in HuskTowns" } }
            .getOrDefault(false)
    }
}
