package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.Fight
import ru.astrainteractive.aspekt.module.duel.fight.model.FightHealth
import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.fight.model.Fighter
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.util.tryCast
import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

internal fun Fight.selectFighters(): List<Fighter> = listOf(first, second)

internal fun Fight.hasFighter(id: PlayerId): Boolean = selectFighters().any { fighter -> fighter.id == id }

internal fun Fight.selectOpponentId(id: PlayerId): PlayerId = if (first.id == id) second.id else first.id

internal fun Fight.canAffect(sourceId: PlayerId?): Boolean {
    return stage is FightStage.Active && sourceId != null && hasFighter(sourceId)
}

internal fun Fight.isCausePassing(cause: DuelConfiguration.Damage.Cause?): Boolean {
    return stage is FightStage.Active && cause != null && cause in rules.damage.passingCauses
}

internal fun Fight.canUseItems(): Boolean = stage !is FightStage.Countdown || rules.countdown.canUseItems

internal fun Fight.isDefeatOutside(): Boolean {
    return stage is FightStage.Active && rules.bounds.behaviour == DuelConfiguration.Bounds.Behaviour.DEFEAT
}

internal fun Fight.finish(outcome: FightOutcome): Fight {
    return if (stage.isOver()) this else copy(stage = FightStage.Finished(outcome))
}

internal fun Fight.concede(loser: PlayerId): Fight {
    if (!hasFighter(loser)) return this
    return finish(FightOutcome.Victory(winner = selectOpponentId(loser), loser = loser))
}

internal fun Fight.leave(id: PlayerId, now: Instant): Fight {
    if (stage.isOver()) return this
    val isCountdown = stage is FightStage.Countdown
    val isResultless = rules.countdown.quitOutcome == DuelConfiguration.Countdown.QuitOutcome.NO_RESULT
    val left = if (hasFighter(id) && isCountdown && isResultless) finish(FightOutcome.NoResult) else concede(id)
    val foughtFor = stage.tryCast<FightStage.Active>()
        ?.let { active -> rules.timeLimit.durationSeconds.seconds - (active.endsAt - now) }
        ?: Duration.ZERO
    return left.copy(isWinCounted = foughtFor >= rules.finish.minWinDurationSeconds.seconds)
}

internal fun Fight.advance(now: Instant, health: FightHealth): Fight {
    return when (stage) {
        is FightStage.Countdown -> {
            val remaining = stage.endsAt - now
            if (remaining.isPositive()) {
                copy(stage = stage.copy(announcedSeconds = ceil(remaining / 1.seconds).toInt()))
            } else {
                copy(stage = FightStage.Active(endsAt = now + rules.timeLimit.durationSeconds.seconds))
            }
        }

        is FightStage.Active -> {
            val isHealthDecisive = rules.timeLimit.outcome == DuelConfiguration.TimeLimit.Outcome.HEALTHIER_WINS
            when {
                now < stage.endsAt -> this
                isHealthDecisive && health.first > health.second -> concede(second.id)
                isHealthDecisive && health.second > health.first -> concede(first.id)
                else -> finish(FightOutcome.Draw)
            }
        }

        is FightStage.Finished -> this
    }
}
