package ru.astrainteractive.aspekt.module.gathering.command

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.aspekt.core.command.api.CommandExceptionHandler
import ru.astrainteractive.aspekt.core.plugin.model.PluginPermission
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.statusNext
import ru.astrainteractive.aspekt.core.plugin.util.statusRunning
import ru.astrainteractive.aspekt.core.plugin.util.stopDone
import ru.astrainteractive.aspekt.module.gathering.model.GatheringStatus
import ru.astrainteractive.aspekt.module.gathering.model.StopGatheringResult
import ru.astrainteractive.aspekt.module.gathering.usecase.FindGatheringStatusUseCase
import ru.astrainteractive.aspekt.module.gathering.usecase.StopGatheringUseCase
import ru.astrainteractive.aspekt.module.gathering.util.roundUp
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class GatheringLiteralArgumentBuilder(
    translationKrate: CachedKrate<PluginTranslation>,
    private val scope: CoroutineScope,
    private val findGatheringStatusUseCase: FindGatheringStatusUseCase,
    private val stopGatheringUseCase: StopGatheringUseCase,
    private val startLiteralArgumentBuilder: StartLiteralArgumentBuilder,
    private val multiplatformCommand: MultiplatformCommand,
    private val commandExceptionHandler: CommandExceptionHandler
) {
    private val translation by translationKrate

    private fun buildStatusReply(status: GatheringStatus): List<LocalizableComponent> {
        if (status !is GatheringStatus.Known) return listOf(translation.gathering.unavailable)
        val current = status.current
            ?.let { current -> translation.gathering.statusRunning(current.name, current.timeLeft.roundUp()) }
            ?: translation.gathering.statusIdle
        val next = status.next
            ?.let { next ->
                translation.gathering.statusNext(
                    name = next.name,
                    start = next.start,
                    timeZone = next.timeZone.id,
                    timeLeft = next.timeLeft.roundUp()
                )
            }
            ?: translation.gathering.statusNothingScheduled
        return listOf(current, next)
    }

    fun build(): LiteralArgumentBuilder<Any> {
        return with(multiplatformCommand) {
            command("gathering") {
                runs(commandExceptionHandler::onException) { ctx ->
                    val sender = ctx.getSender()
                    scope.launch {
                        buildStatusReply(findGatheringStatusUseCase.invoke()).forEach(sender::sendMessage)
                    }
                }
                startLiteralArgumentBuilder.appendTo(this)
                literal("stop") {
                    runs(commandExceptionHandler::onException) { ctx ->
                        ctx.requirePermission(PluginPermission.GATHERING_MANAGE)
                        val sender = ctx.getSender()
                        scope.launch {
                            val result = stopGatheringUseCase.invoke()
                            val reply: LocalizableComponent = when (result) {
                                is StopGatheringResult.Stopped -> translation.gathering.stopDone(result.id.value)
                                StopGatheringResult.NothingRunning -> translation.gathering.statusIdle
                                StopGatheringResult.Unavailable -> translation.gathering.unavailable
                            }
                            sender.sendMessage(reply)
                        }
                    }
                }
            }
        }
    }
}
