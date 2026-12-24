package ru.astrainteractive.aspekt.module.newbee.util

import ru.astrainteractive.aspekt.module.newbee.model.NewBeeConfiguration
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

private val MIN_NEW_BEE_DURATION = 1.minutes

private val BACK_AFTER_DEATH_PERMISSIONS = setOf("essentials.back", "essentials.back.ondeath")

internal val NewBeeConfiguration.problems: List<String>
    get() = buildList {
        if (newBeeDuration < MIN_NEW_BEE_DURATION) {
            val defaultDuration = NewBeeConfiguration().newBeeDuration
            add("newbee_duration $newBeeDuration is below $MIN_NEW_BEE_DURATION, $defaultDuration is used instead")
        }
        if (permissions.any(String::isBlank)) {
            add("permissions has a blank entry, it is skipped")
        }
        if (permissions.all(String::isBlank)) {
            add("permissions has no entries, new players get nothing")
        }
    }

internal val NewBeeConfiguration.isBackAfterDeathGranted: Boolean
    get() = permissions.containsAll(BACK_AFTER_DEATH_PERMISSIONS)

internal fun NewBeeConfiguration.withoutProblems(): NewBeeConfiguration {
    return copy(
        newBeeDuration = newBeeDuration
            .takeIf { duration -> duration >= MIN_NEW_BEE_DURATION }
            ?: NewBeeConfiguration().newBeeDuration,
        permissions = permissions.filter(String::isNotBlank)
    )
}

internal fun NewBeeConfiguration.timeLeft(playDuration: Duration): Duration {
    return newBeeDuration.minus(playDuration).coerceAtLeast(Duration.ZERO)
}

internal fun NewBeeConfiguration.isPermitted(playDuration: Duration): Boolean {
    return permissions.isNotEmpty() && timeLeft(playDuration).isPositive()
}

internal fun NewBeeConfiguration.isWelcomeDue(playDuration: Duration): Boolean {
    return isJoinMessageEnabled && isPermitted(playDuration)
}
