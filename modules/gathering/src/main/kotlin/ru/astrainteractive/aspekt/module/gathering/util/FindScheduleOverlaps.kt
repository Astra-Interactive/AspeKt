package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.Gathering
import ru.astrainteractive.aspekt.module.gathering.model.GatheringOverlap
import kotlin.time.Instant

private const val CHECKED_WEEKS = 53

private fun Gathering.isOverlapping(other: Gathering, now: Instant): Boolean {
    val ownSchedule = schedule ?: return false
    val otherSchedule = other.schedule ?: return false
    return generateSequence(ownSchedule.computeStartAfter(now), ownSchedule::computeStartAfter)
        .take(CHECKED_WEEKS)
        .any { start ->
            val previousEnd = otherSchedule.computeStartAtOrBefore(start) + other.duration
            previousEnd > start || otherSchedule.computeStartAfter(start) < start + duration
        }
}

internal fun findScheduleOverlaps(gatherings: List<Gathering>, now: Instant): List<GatheringOverlap> {
    return gatherings.flatMapIndexed { index, first ->
        gatherings
            .drop(index + 1)
            .filter { second -> first.isOverlapping(second, now) }
            .map { second -> GatheringOverlap(firstId = first.id, secondId = second.id) }
    }
}
