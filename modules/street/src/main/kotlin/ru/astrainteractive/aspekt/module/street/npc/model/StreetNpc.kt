package ru.astrainteractive.aspekt.module.street.npc.model

import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.street.model.StreetPosition

internal data class StreetNpc(
    val ownerId: PlayerId,
    val kind: StreetNpcKind,
    val position: StreetPosition,
    val label: String,
    val command: String
)
