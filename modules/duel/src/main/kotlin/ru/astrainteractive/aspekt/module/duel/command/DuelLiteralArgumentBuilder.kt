package ru.astrainteractive.aspekt.module.duel.command

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import ru.astrainteractive.aspekt.core.command.api.CommandExceptionHandler
import ru.astrainteractive.aspekt.core.plugin.model.PluginPermission
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.queued
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaPointKind
import ru.astrainteractive.aspekt.module.duel.fight.model.LeaveResult
import ru.astrainteractive.aspekt.module.duel.fight.usecase.LeaveDuelUseCase
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinResult
import ru.astrainteractive.aspekt.module.duel.queue.usecase.JoinQueueUseCase
import ru.astrainteractive.aspekt.module.duel.util.selectObstacle
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class DuelLiteralArgumentBuilder(
    translationKrate: CachedKrate<PluginTranslation>,
    private val joinQueueUseCase: JoinQueueUseCase,
    private val leaveDuelUseCase: LeaveDuelUseCase,
    private val setPointCommandExecutor: SetPointCommandExecutor,
    private val multiplatformCommand: MultiplatformCommand,
    private val commandExceptionHandler: CommandExceptionHandler
) {
    private val translation by translationKrate

    private fun joinQueue(id: PlayerId): LocalizableComponent {
        return when (val result = joinQueueUseCase.invoke(id)) {
            is JoinResult.Queued -> translation.duel.queued(result.position)
            is JoinResult.Refused -> translation.duel.selectObstacle(result.obstacle)
            JoinResult.AlreadyQueued -> translation.duel.alreadyQueued
            JoinResult.AlreadyFighting -> translation.duel.alreadyFighting
            JoinResult.NotReady -> translation.duel.notReady
        }
    }

    private fun leaveDuel(id: PlayerId): LocalizableComponent? {
        return when (leaveDuelUseCase.invoke(id)) {
            LeaveResult.LEFT_FIGHT -> null
            LeaveResult.LEFT_QUEUE -> translation.duel.queueLeft
            LeaveResult.NOT_JOINED -> translation.duel.notQueued
        }
    }

    fun create(): LiteralArgumentBuilder<Any> {
        return with(multiplatformCommand) {
            command("duel") {
                literal("join") {
                    runs(commandExceptionHandler::onException) { ctx ->
                        val player = ctx.requirePlayer()
                        player.sendMessage(joinQueue(PlayerId(player.uuid)))
                    }
                }
                literal("leave") {
                    runs(commandExceptionHandler::onException) { ctx ->
                        val player = ctx.requirePlayer()
                        leaveDuel(PlayerId(player.uuid))?.let(player::sendMessage)
                    }
                }
                literal("set") {
                    ArenaPointKind.entries.forEach { kind ->
                        literal(kind.label) {
                            runs(commandExceptionHandler::onException) { ctx ->
                                ctx.requirePermission(PluginPermission.DUEL_SET)
                                setPointCommandExecutor.execute(ctx.requirePlayer(), kind)
                            }
                        }
                    }
                }
            }
        }
    }
}
