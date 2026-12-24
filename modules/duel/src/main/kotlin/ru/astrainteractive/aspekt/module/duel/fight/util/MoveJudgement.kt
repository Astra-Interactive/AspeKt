package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.arena.util.isBelowBounds
import ru.astrainteractive.aspekt.module.duel.arena.util.isInBounds
import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.fight.model.MoveVerdict
import ru.astrainteractive.aspekt.module.duel.fight.model.TeleportItem
import ru.astrainteractive.aspekt.module.duel.model.DuelLocation

internal fun judgeMove(
    fight: Fight,
    from: DuelLocation,
    to: DuelLocation
): MoveVerdict {
    val isShifted = from.x != to.x || from.z != to.z || to.y > from.y
    val isHeld = fight.stage is FightStage.Countdown && !fight.rules.countdown.canMove && isShifted
    return when {
        isHeld -> MoveVerdict.CANCEL
        isInBounds(to, fight.arena.bounds) -> MoveVerdict.PASS
        fight.isDefeatOutside() -> MoveVerdict.DEFEAT
        isBelowBounds(to, fight.arena.bounds) -> MoveVerdict.PASS
        else -> MoveVerdict.CANCEL
    }
}

internal fun canTeleport(
    fight: Fight,
    item: TeleportItem?,
    to: DuelLocation
): Boolean {
    val isInside = fight.stage is FightStage.Active && isInBounds(to, fight.arena.bounds)
    return when (item) {
        TeleportItem.ENDER_PEARL -> fight.rules.teleports.canUseEnderPearl && isInside
        TeleportItem.CHORUS_FRUIT -> fight.rules.teleports.canUseChorusFruit && isInside
        null -> fight.stage.isOver() || fight.selectFighters().any { fighter -> fighter.start == to }
    }
}
