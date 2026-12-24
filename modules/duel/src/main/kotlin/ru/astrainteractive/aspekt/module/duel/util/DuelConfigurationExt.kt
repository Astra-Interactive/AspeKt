package ru.astrainteractive.aspekt.module.duel.util

import ru.astrainteractive.aspekt.module.duel.arena.model.Arena
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaResolution
import ru.astrainteractive.aspekt.module.duel.arena.util.resolveArena
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal fun DuelConfiguration.findArena(): Arena? {
    return arena.resolveArena()
        .tryCast<ArenaResolution.Ready>()
        ?.arena
}
