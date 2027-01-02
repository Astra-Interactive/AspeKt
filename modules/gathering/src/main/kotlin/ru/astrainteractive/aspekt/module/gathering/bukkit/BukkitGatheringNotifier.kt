package ru.astrainteractive.aspekt.module.gathering.bukkit

import kotlinx.coroutines.withContext
import org.bukkit.Bukkit
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.approaching
import ru.astrainteractive.aspekt.core.plugin.util.ended
import ru.astrainteractive.aspekt.core.plugin.util.started
import ru.astrainteractive.aspekt.module.gathering.api.GatheringNotifier
import ru.astrainteractive.aspekt.module.gathering.model.GatheringNotice
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.aspekt.module.gathering.util.isSentToChat
import ru.astrainteractive.aspekt.module.gathering.util.roundUp
import ru.astrainteractive.aspekt.module.gathering.util.toLogDescription
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.toPlainText
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astralibs.server.bridge.broadcast
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.util.Locale

internal class BukkitGatheringNotifier(
    translationKrate: CachedKrate<PluginTranslation>,
    private val settingsKrate: CachedKrate<GatheringSettings?>,
    private val platformServer: PlatformServer,
    private val dispatchers: KotlinDispatchers
) : GatheringNotifier,
    Logger by JUtiltLogger("AspeKt-BukkitGatheringNotifier") {
    private val translation by translationKrate

    private fun dispatch(command: String) {
        runCatching { Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command) }
            .onSuccess { isFound -> if (!isFound) warn { "The notice command is unknown: $command" } }
            .onFailure { t -> error(t) { "The notice command failed: $command" } }
    }

    private suspend fun runCommands(templates: List<String>, message: LocalizableComponent, locale: Locale) {
        if (templates.isEmpty()) return
        val text = message.toPlainText(locale).replace(LINE_BREAK, " ")
        val commands = templates.map { template -> template.replace(MESSAGE_PLACEHOLDER, text) }
        withContext(dispatchers.Main) {
            if (Bukkit.isPrimaryThread()) {
                commands.forEach(::dispatch)
            } else {
                warn { "The notice commands are not run, the plugin is disabled: $commands" }
            }
        }
    }

    override fun hasRecipients(): Boolean = Bukkit.getOnlinePlayers().isNotEmpty()

    override suspend fun send(notice: GatheringNotice) {
        val settings = settingsKrate.cachedValue
        val isSent = settings != null && isSentToChat(notice, settings)
        info { "Gathering ${notice.toLogDescription()}, sent to chat: $isSent" }
        if (!isSent) return
        val message: LocalizableComponent = when (notice) {
            is GatheringNotice.Approaching -> {
                translation.gathering.approaching(notice.gathering.name, notice.timeLeft.roundUp())
            }

            is GatheringNotice.Started -> {
                translation.gathering.started(notice.gathering.name, notice.timeLeft.roundUp())
            }

            is GatheringNotice.Ended -> {
                translation.gathering.ended(notice.gathering?.name ?: LocalizedText.shared(notice.id.value))
            }

            is GatheringNotice.Skipped -> return

            is GatheringNotice.FinishedStartIgnored -> return

            is GatheringNotice.ImpossibleRunningEnded -> return
        }
        platformServer.broadcast(message)
        runCommands(
            templates = settings.noticeCommands.orEmpty(),
            message = message,
            locale = settings.noticeCommandsLocale ?: Locale.ROOT
        )
    }

    companion object {
        private const val MESSAGE_PLACEHOLDER = "%message%"
        private val LINE_BREAK = Regex("\\R")
    }
}
