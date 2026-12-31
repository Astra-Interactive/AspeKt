package ru.astrainteractive.aspekt.module.street.command

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import org.bukkit.Bukkit
import ru.astrainteractive.aspekt.core.command.api.CommandExceptionHandler
import ru.astrainteractive.aspekt.core.plugin.model.PluginPermission
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.street.model.StreetPosition
import ru.astrainteractive.aspekt.module.street.npc.api.StreetNpcGateway
import ru.astrainteractive.aspekt.module.street.npc.model.PlaceNpcResult
import ru.astrainteractive.aspekt.module.street.npc.model.RemoveNpcResult
import ru.astrainteractive.aspekt.module.street.npc.model.StreetNpcKind
import ru.astrainteractive.aspekt.module.street.npc.usecase.PlaceStreetNpcUseCase
import ru.astrainteractive.aspekt.module.street.plot.model.ClaimPlotResult
import ru.astrainteractive.aspekt.module.street.plot.usecase.ClaimPlotUseCase
import ru.astrainteractive.aspekt.module.street.util.toStreetPosition
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class StreetLiteralArgumentBuilder(
    translationKrate: CachedKrate<PluginTranslation>,
    private val claimPlotUseCase: ClaimPlotUseCase,
    private val placeStreetNpcUseCase: PlaceStreetNpcUseCase,
    private val npcGateway: StreetNpcGateway,
    private val multiplatformCommand: MultiplatformCommand,
    private val commandExceptionHandler: CommandExceptionHandler
) {
    private val translation by translationKrate

    private fun findPosition(player: OnlineKPlayer): StreetPosition? {
        return Bukkit.getPlayer(player.uuid)?.location?.toStreetPosition()
    }

    private fun claim(player: OnlineKPlayer): LocalizableComponent {
        val position = findPosition(player) ?: return translation.street.unavailable
        return when (claimPlotUseCase.invoke(PlayerId(player.uuid), position)) {
            ClaimPlotResult.CLAIMED -> translation.street.claimed
            ClaimPlotResult.NOT_A_PLOT -> translation.street.notPlot
            ClaimPlotResult.OTHER_TOWN -> translation.street.otherTown
            ClaimPlotResult.OCCUPIED -> translation.street.occupied
            ClaimPlotResult.ALREADY_HAS_PLOT -> translation.street.alreadyHasPlot
            ClaimPlotResult.UNAVAILABLE -> translation.street.unavailable
        }
    }

    private fun place(player: OnlineKPlayer, kind: StreetNpcKind): LocalizableComponent {
        val position = findPosition(player) ?: return translation.street.unavailable
        val result = placeStreetNpcUseCase.invoke(
            ownerId = PlayerId(player.uuid),
            ownerName = player.name,
            kind = kind,
            position = position
        )
        return when (result) {
            PlaceNpcResult.PLACED -> translation.street.npcPlaced
            PlaceNpcResult.MOVED -> translation.street.npcMoved
            PlaceNpcResult.NOT_OWN_PLOT -> translation.street.notOwnPlot
            PlaceNpcResult.NPCS_LOADING -> translation.street.npcsLoading
            PlaceNpcResult.UNSAFE_OWNER_NAME -> translation.street.unsafeName
            PlaceNpcResult.UNAVAILABLE -> translation.street.unavailable
            PlaceNpcResult.FAILED -> translation.street.npcFailed
        }
    }

    private fun remove(player: OnlineKPlayer, kind: StreetNpcKind): LocalizableComponent {
        return when (npcGateway.remove(PlayerId(player.uuid), kind)) {
            RemoveNpcResult.REMOVED -> translation.street.npcRemoved
            RemoveNpcResult.MISSING -> translation.street.npcMissing
            RemoveNpcResult.NPCS_LOADING -> translation.street.npcsLoading
            RemoveNpcResult.FAILED -> translation.street.npcFailed
        }
    }

    fun build(): LiteralArgumentBuilder<Any> {
        return with(multiplatformCommand) {
            command("plot") {
                literal("claim") {
                    runs(commandExceptionHandler::onException) { ctx ->
                        ctx.requirePermission(PluginPermission.PLOT_CLAIM)
                        val player = ctx.requirePlayer()
                        player.sendMessage(claim(player))
                    }
                }
                literal("npc") {
                    StreetNpcKind.entries.forEach { kind ->
                        literal(kind.label) {
                            runs(commandExceptionHandler::onException) { ctx ->
                                ctx.requirePermission(PluginPermission.PLOT_NPC)
                                val player = ctx.requirePlayer()
                                player.sendMessage(place(player, kind))
                            }
                        }
                    }
                    literal("remove") {
                        StreetNpcKind.entries.forEach { kind ->
                            literal(kind.label) {
                                runs(commandExceptionHandler::onException) { ctx ->
                                    ctx.requirePermission(PluginPermission.PLOT_NPC)
                                    val player = ctx.requirePlayer()
                                    player.sendMessage(remove(player, kind))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
