package ru.astrainteractive.aspekt.module.gathering.bukkit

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
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class BukkitGatheringNotifier(
    translationKrate: CachedKrate<PluginTranslation>,
    private val settingsKrate: CachedKrate<GatheringSettings?>
) : GatheringNotifier,
    Logger by JUtiltLogger("AspeKt-BukkitGatheringNotifier") {
    private val translation by translationKrate

    override fun hasRecipients(): Boolean = Bukkit.getOnlinePlayers().isNotEmpty()

    override suspend fun send(notice: GatheringNotice) {
        val isSent = settingsKrate.cachedValue?.let { settings -> isSentToChat(notice, settings) } == true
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
        Bukkit.getOnlinePlayers().forEach { player -> player.sendMessage(message.toComponent(player.locale())) }
    }
}
