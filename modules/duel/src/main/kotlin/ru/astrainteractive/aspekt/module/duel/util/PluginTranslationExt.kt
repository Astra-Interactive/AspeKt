package ru.astrainteractive.aspekt.module.duel.util

import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.arenaTooLow
import ru.astrainteractive.aspekt.module.duel.arena.model.ArenaResolution
import ru.astrainteractive.aspekt.module.duel.queue.model.JoinObstacle
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent

internal fun PluginTranslation.Duel.selectObstacle(obstacle: JoinObstacle): LocalizableComponent {
    return when (obstacle) {
        JoinObstacle.OFFLINE -> startFailed
        JoinObstacle.DEAD -> refusedDead
        JoinObstacle.SLEEPING -> refusedSleeping
        JoinObstacle.NOT_SURVIVAL -> refusedGameMode
        JoinObstacle.FLYING -> refusedFlight
        JoinObstacle.GOD_MODE -> refusedGodMode
        JoinObstacle.UNREADABLE_TICKET -> refusedTicket
    }
}

internal fun PluginTranslation.Duel.selectResolution(resolution: ArenaResolution): LocalizableComponent {
    return when (resolution) {
        is ArenaResolution.Ready -> arenaReady
        ArenaResolution.PointMissing -> arenaPointMissing
        ArenaResolution.DifferentWorlds -> arenaDifferentWorlds
        is ArenaResolution.TooLow -> arenaTooLow(resolution.minHeight)
        ArenaResolution.StartOutside -> arenaStartOutside
        ArenaResolution.ExitInside -> arenaExitInside
    }
}
