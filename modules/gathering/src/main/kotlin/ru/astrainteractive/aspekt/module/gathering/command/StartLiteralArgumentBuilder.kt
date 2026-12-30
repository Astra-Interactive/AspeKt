package ru.astrainteractive.aspekt.module.gathering.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.aspekt.core.command.api.CommandExceptionHandler
import ru.astrainteractive.aspekt.core.plugin.model.PluginPermission
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.alreadyRunning
import ru.astrainteractive.aspekt.core.plugin.util.notFound
import ru.astrainteractive.aspekt.core.plugin.util.overlapped
import ru.astrainteractive.aspekt.core.plugin.util.replacementPlanned
import ru.astrainteractive.aspekt.core.plugin.util.scheduledStartCounted
import ru.astrainteractive.aspekt.core.plugin.util.startDone
import ru.astrainteractive.aspekt.core.plugin.util.wrongDuration
import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringId
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.model.StartGatheringResult
import ru.astrainteractive.aspekt.module.gathering.usecase.StartGatheringUseCase
import ru.astrainteractive.aspekt.module.gathering.util.parseDuration
import ru.astrainteractive.aspekt.module.gathering.util.roundUp
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.exception.LocalizableComponentCommandException
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.server.KAudience
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import kotlin.time.Duration

internal class StartLiteralArgumentBuilder(
    translationKrate: CachedKrate<PluginTranslation>,
    private val settingsKrate: CachedKrate<GatheringSettings?>,
    private val scope: CoroutineScope,
    private val startGatheringUseCase: StartGatheringUseCase,
    private val multiplatformCommand: MultiplatformCommand,
    private val commandExceptionHandler: CommandExceptionHandler
) {
    private val translation by translationKrate

    private fun start(sender: KAudience, rawId: String, duration: Duration?) {
        scope.launch {
            val result = startGatheringUseCase.invoke(GatheringId(rawId), duration)
            val reply: List<LocalizableComponent> = when (result) {
                is StartGatheringResult.Started -> listOfNotNull(
                    translation.gathering.startDone(result.name, result.timeLeft.roundUp()),
                    result.replacement?.let { replacement ->
                        translation.gathering.replacementPlanned(replacement.name, replacement.start)
                    },
                    result.countedStart?.let(translation.gathering::scheduledStartCounted)
                )

                is StartGatheringResult.AlreadyRunning -> {
                    listOf(translation.gathering.alreadyRunning(result.id.value))
                }

                is StartGatheringResult.NotFound -> {
                    val knownIds = result.knownIds.joinToString(transform = GatheringId::value)
                    listOf(translation.gathering.notFound(result.id.value, knownIds))
                }

                is StartGatheringResult.Overlapped -> {
                    listOf(translation.gathering.overlapped(result.name, result.start))
                }

                StartGatheringResult.Unavailable -> listOf(translation.gathering.unavailable)
            }
            reply.forEach(sender::sendMessage)
        }
    }

    fun appendTo(parent: LiteralArgumentBuilder<Any>) {
        with(multiplatformCommand) {
            parent.literal("start") {
                argument(
                    "id",
                    StringArgumentType.word()
                ) { idArg ->
                    hints {
                        settingsKrate.cachedValue
                            ?.catalog
                            ?.gatherings
                            .orEmpty()
                            .map { gathering -> gathering.id.value }
                    }
                    runs(commandExceptionHandler::onException) { ctx ->
                        ctx.requirePermission(PluginPermission.GATHERING_MANAGE)
                        start(
                            sender = ctx.getSender(),
                            rawId = ctx.requireArgument(idArg),
                            duration = null
                        )
                    }
                    argument(
                        "duration",
                        StringArgumentType.word()
                    ) { durationArg ->
                        hints { DURATION_HINTS }
                        runs(commandExceptionHandler::onException) { ctx ->
                            ctx.requirePermission(PluginPermission.GATHERING_MANAGE)
                            val raw = ctx.requireArgument(durationArg)
                            val duration = parseDuration(raw, Gathering.ALLOWED_DURATION).getOrElse { _ ->
                                throw LocalizableComponentCommandException(translation.gathering.wrongDuration(raw))
                            }
                            start(
                                sender = ctx.getSender(),
                                rawId = ctx.requireArgument(idArg),
                                duration = duration
                            )
                        }
                    }
                }
            }
        }
    }

    companion object {
        private val DURATION_HINTS = listOf(
            "30m",
            "1h",
            "2h"
        )
    }
}
