@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.newbee.util

import ru.astrainteractive.aspekt.module.newbee.model.NewBeeConfiguration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class NewBeeConfigurationExtTest {
    private val defaultConfiguration = NewBeeConfiguration()
    private val customConfiguration = NewBeeConfiguration(
        isEnabled = true,
        permissions = listOf("essentials.back"),
        isJoinMessageEnabled = false
    )

    @Test
    fun GIVEN_default_configuration_and_10_minutes_played_WHEN_time_left_is_computed_THEN_50_minutes_are_left() {
        assertEquals(50.minutes, defaultConfiguration.timeLeft(10.minutes))
    }

    @Test
    fun GIVEN_default_configuration_and_1_hour_played_WHEN_time_left_is_computed_THEN_nothing_is_left() {
        assertEquals(Duration.ZERO, defaultConfiguration.timeLeft(1.hours))
    }

    @Test
    fun GIVEN_default_configuration_and_2_hours_played_WHEN_time_left_is_computed_THEN_zero_not_negative() {
        assertEquals(Duration.ZERO, defaultConfiguration.timeLeft(2.hours))
    }

    @Test
    fun GIVEN_zero_newbee_duration_WHEN_problems_are_fixed_THEN_duration_is_one_hour_and_other_fields_kept() {
        val configuration = customConfiguration.copy(newBeeDuration = Duration.ZERO)

        assertTrue(configuration.problems.isNotEmpty())
        assertEquals(customConfiguration.copy(newBeeDuration = 1.hours), configuration.withoutProblems())
    }

    @Test
    fun GIVEN_negative_newbee_duration_WHEN_problems_are_fixed_THEN_duration_is_one_hour_and_other_fields_kept() {
        val configuration = customConfiguration.copy(newBeeDuration = (-1).hours)

        assertTrue(configuration.problems.isNotEmpty())
        assertEquals(customConfiguration.copy(newBeeDuration = 1.hours), configuration.withoutProblems())
    }

    @Test
    fun GIVEN_blank_permission_WHEN_problems_are_checked_THEN_one_problem_and_blank_is_removed() {
        val configuration = defaultConfiguration.copy(permissions = listOf("", "essentials.back"))

        assertEquals(1, configuration.problems.size)
        assertEquals(listOf("essentials.back"), configuration.withoutProblems().permissions)
    }

    @Test
    fun GIVEN_no_permissions_WHEN_problems_are_fixed_THEN_permissions_stay_empty() {
        val configuration = defaultConfiguration.copy(permissions = emptyList())

        assertTrue(configuration.problems.isNotEmpty())
        assertTrue(configuration.withoutProblems().permissions.isEmpty())
    }

    @Test
    fun GIVEN_default_configuration_WHEN_problems_are_checked_THEN_no_problems_and_fixing_changes_nothing() {
        assertTrue(defaultConfiguration.problems.isEmpty())
        assertEquals(defaultConfiguration, defaultConfiguration.withoutProblems())
    }

    @Test
    fun GIVEN_default_permissions_WHEN_back_after_death_is_checked_THEN_granted() {
        assertTrue(defaultConfiguration.isBackAfterDeathGranted)
    }

    @Test
    fun GIVEN_default_permissions_and_another_node_WHEN_back_after_death_is_checked_THEN_granted() {
        val configuration = defaultConfiguration.copy(
            permissions = listOf(
                "essentials.back",
                "essentials.back.ondeath",
                "essentials.home"
            )
        )

        assertTrue(configuration.isBackAfterDeathGranted)
    }

    @Test
    fun GIVEN_only_back_permission_WHEN_back_after_death_is_checked_THEN_not_granted() {
        val configuration = defaultConfiguration.copy(permissions = listOf("essentials.back"))

        assertFalse(configuration.isBackAfterDeathGranted)
    }
}
