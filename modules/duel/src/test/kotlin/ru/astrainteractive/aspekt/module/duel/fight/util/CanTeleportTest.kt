@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.duel.fight.util

import ru.astrainteractive.aspekt.module.duel.fight.model.FightOutcome
import ru.astrainteractive.aspekt.module.duel.fight.model.FightStage
import ru.astrainteractive.aspekt.module.duel.fight.model.TeleportItem
import ru.astrainteractive.aspekt.module.duel.model.DuelConfiguration
import ru.astrainteractive.aspekt.module.duel.testArena
import ru.astrainteractive.aspekt.module.duel.testFight
import ru.astrainteractive.aspekt.module.duel.testLocation
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class CanTeleportTest {
    private val ownStart = testArena().firstStart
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
    private val activeFight = testFight(stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds))
    private val countdownFight = testFight(
        stage = FightStage.Countdown(endsAt = TEST_INSTANT + 5.seconds, announcedSeconds = null)
    )
    private val finishedFight = testFight(stage = FightStage.Finished(FightOutcome.Draw))

    private fun rulesWithoutEnderPearl(): DuelConfiguration {
        return DuelConfiguration(teleports = DuelConfiguration.Teleports(canUseEnderPearl = false))
    }

    @Test
    fun GIVEN_no_item_WHEN_fighter_teleports_to_own_start_THEN_teleport_is_allowed() {
        val allowed = canTeleport(
            fight = countdownFight,
            item = null,
            to = ownStart
        )

        assertTrue(allowed)
    }

    @Test
    fun GIVEN_no_item_and_active_fight_WHEN_teleport_inside_elsewhere_THEN_teleport_is_denied() {
        val allowed = canTeleport(
            fight = activeFight,
            item = null,
            to = insideElsewhere
        )

        assertFalse(allowed)
    }

    @Test
    fun GIVEN_no_item_and_active_fight_WHEN_teleport_outside_THEN_teleport_is_denied() {
        val allowed = canTeleport(
            fight = activeFight,
            item = null,
            to = outside
        )

        assertFalse(allowed)
    }

    @Test
    fun GIVEN_no_item_and_finished_fight_WHEN_teleport_outside_THEN_teleport_is_allowed() {
        val allowed = canTeleport(
            fight = finishedFight,
            item = null,
            to = outside
        )

        assertTrue(allowed)
    }

    @Test
    fun GIVEN_ender_pearl_and_active_fight_WHEN_teleport_inside_THEN_teleport_is_allowed() {
        val allowed = canTeleport(
            fight = activeFight,
            item = TeleportItem.ENDER_PEARL,
            to = insideElsewhere
        )

        assertTrue(allowed)
    }

    @Test
    fun GIVEN_ender_pearl_and_active_fight_WHEN_teleport_outside_THEN_teleport_is_denied() {
        val allowed = canTeleport(
            fight = activeFight,
            item = TeleportItem.ENDER_PEARL,
            to = outside
        )

        assertFalse(allowed)
    }

    @Test
    fun GIVEN_ender_pearl_and_countdown_WHEN_teleport_inside_THEN_teleport_is_denied() {
        val allowed = canTeleport(
            fight = countdownFight,
            item = TeleportItem.ENDER_PEARL,
            to = insideElsewhere
        )

        assertFalse(allowed)
    }

    @Test
    fun GIVEN_ender_pearl_disabled_and_active_fight_WHEN_teleport_inside_THEN_teleport_is_denied() {
        val fight = testFight(
            stage = FightStage.Active(endsAt = TEST_INSTANT + 300.seconds),
            rules = rulesWithoutEnderPearl()
        )

        val allowed = canTeleport(
            fight = fight,
            item = TeleportItem.ENDER_PEARL,
            to = insideElsewhere
        )

        assertFalse(allowed)
    }

    private companion object {
        val TEST_INSTANT = Instant.parse("2026-01-01T00:00:00Z")
    }
}
