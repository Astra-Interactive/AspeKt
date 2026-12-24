@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.fight.model.TeleportItem
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testInstant
import ru.astrainteractive.aspekt.module.duel.testLocation
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class CanTeleportChorusFruitTest {
    private val insideElsewhere = testLocation(
        x = 5.0,
        y = 61.0,
        z = 5.0
    )
    private val outside = testLocation(
        x = 20.0,
        y = 61.0,
        z = 5.0
    )
    private val activeStage = FightStage.Active(endsAt = testInstant + 300.seconds)
    private val countdownStage = FightStage.Countdown(endsAt = testInstant + 5.seconds, announcedSeconds = null)

    private fun rulesWithoutChorusFruit(): DuelConfiguration {
        return DuelConfiguration(teleports = DuelConfiguration.Teleports(canUseChorusFruit = false))
    }

    @Test
    fun GIVEN_chorus_fruit_and_active_fight_WHEN_teleport_inside_THEN_teleport_is_allowed() {
        val fight = testFight(stage = activeStage)

        val allowed = canTeleport(
            fight = fight,
            item = TeleportItem.CHORUS_FRUIT,
            to = insideElsewhere
        )

        assertTrue(allowed)
    }

    @Test
    fun GIVEN_chorus_fruit_and_active_fight_WHEN_teleport_outside_THEN_teleport_is_denied() {
        val fight = testFight(stage = activeStage)

        val allowed = canTeleport(
            fight = fight,
            item = TeleportItem.CHORUS_FRUIT,
            to = outside
        )

        assertFalse(allowed)
    }

    @Test
    fun GIVEN_chorus_fruit_and_countdown_WHEN_teleport_inside_THEN_teleport_is_denied() {
        val fight = testFight(stage = countdownStage)

        val allowed = canTeleport(
            fight = fight,
            item = TeleportItem.CHORUS_FRUIT,
            to = insideElsewhere
        )

        assertFalse(allowed)
    }

    @Test
    fun GIVEN_chorus_fruit_disabled_and_active_fight_WHEN_teleport_inside_THEN_teleport_is_denied() {
        val fight = testFight(stage = activeStage, rules = rulesWithoutChorusFruit())

        val allowed = canTeleport(
            fight = fight,
            item = TeleportItem.CHORUS_FRUIT,
            to = insideElsewhere
        )

        assertFalse(allowed)
    }
}
