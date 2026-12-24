package ru.astrainteractive.aspekt.module.duel.integration.papi.expansion

import org.bukkit.OfflinePlayer
import ru.astrainteractive.aspekt.module.duel.api.WinRepository
import ru.astrainteractive.aspekt.module.duel.integration.papi.api.PlaceholderRegistration
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.astralibs.expansion.KPlaceholderExpansion

internal class DuelPlaceholderExpansion(
    private val winRepository: WinRepository
) : PlaceholderRegistration, KPlaceholderExpansion(
    "aspektduel",
    "RomanMakeev",
    "1.0.0"
) {
    override fun persist(): Boolean = true

    override fun onRequest(player: OfflinePlayer?, params: String): String? {
        if (player == null || params != "wins") return null
        return winRepository.findWins(PlayerId(player.uniqueId))?.toString().orEmpty()
    }
}
