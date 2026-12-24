package ru.astrainteractive.aspekt.module.pvpguard.bukkit.model

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId

internal sealed interface HarmOrigin {
    data class Damager(
        val id: EntityId,
        val ownerId: PlayerId?
    ) : HarmOrigin

    data object RespawnBlock : HarmOrigin
}
