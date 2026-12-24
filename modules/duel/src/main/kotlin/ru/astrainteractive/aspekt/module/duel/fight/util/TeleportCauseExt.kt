package ru.astrainteractive.aspekt.module.duel.fight.util

import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause
import ru.astrainteractive.aspekt.module.duel.fight.model.TeleportItem

internal fun TeleportCause.findTeleportItem(): TeleportItem? {
    return when (this) {
        TeleportCause.ENDER_PEARL -> TeleportItem.ENDER_PEARL
        TeleportCause.CONSUMABLE_EFFECT -> TeleportItem.CHORUS_FRUIT
        else -> null
    }
}
