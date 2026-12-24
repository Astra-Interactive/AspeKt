package ru.astrainteractive.aspekt.module.duel.bukkit

import org.bukkit.Bukkit
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.countdown
import ru.astrainteractive.aspekt.core.plugin.util.defeat
import ru.astrainteractive.aspekt.core.plugin.util.victory
import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.model.DuelNotice
import ru.astrainteractive.aspekt.module.duel.util.selectObstacle
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.server.util.asKAudience
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class BukkitDuelNotifier(
    translationKrate: CachedKrate<PluginTranslation>
) : DuelNotifier {
    private val translation by translationKrate

    private fun findName(id: PlayerId): String = Bukkit.getOfflinePlayer(id.uuid).name ?: id.uuid.toString()

    private fun selectText(notice: DuelNotice): LocalizableComponent {
        return when (notice) {
            is DuelNotice.Countdown -> {
                translation.duel.countdown(findName(notice.opponentId), notice.seconds)
            }

            is DuelNotice.Victory -> translation.duel.victory(findName(notice.opponentId))
            is DuelNotice.Defeat -> translation.duel.defeat(findName(notice.opponentId))
            is DuelNotice.Refused -> translation.duel.selectObstacle(notice.obstacle)
            DuelNotice.Started -> translation.duel.started
            DuelNotice.Draw -> translation.duel.draw
            DuelNotice.NoResult -> translation.duel.noResult
            DuelNotice.StartFailed -> translation.duel.startFailed
            DuelNotice.QueueClosed -> translation.duel.queueClosed
            DuelNotice.CommandBlocked -> translation.duel.commandBlocked
        }
    }

    override fun send(id: PlayerId, notice: DuelNotice) {
        Bukkit.getPlayer(id.uuid)?.asKAudience()?.sendMessage(selectText(notice))
    }
}
