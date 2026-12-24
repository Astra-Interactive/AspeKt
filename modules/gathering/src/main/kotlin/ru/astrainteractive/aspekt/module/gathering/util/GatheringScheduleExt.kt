package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringSchedule
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant

private fun GatheringSchedule.computeStart(date: LocalDate): Instant {
    return date.atTime(time)
        .atZone(timeZone)
        .toInstant()
        .toKotlinInstant()
}

private fun GatheringSchedule.computeDate(moment: Instant): LocalDate {
    return moment.toJavaInstant()
        .atZone(timeZone)
        .toLocalDate()
}

internal fun GatheringSchedule.computeStartAtOrBefore(moment: Instant): Instant {
    val date = computeDate(moment).with(TemporalAdjusters.previousOrSame(day))
    val start = computeStart(date)
    return if (start <= moment) start else computeStart(date.minusWeeks(1))
}

internal fun GatheringSchedule.computeStartAfter(moment: Instant): Instant {
    val date = computeDate(moment).with(TemporalAdjusters.nextOrSame(day))
    val start = computeStart(date)
    return if (start > moment) start else computeStart(date.plusWeeks(1))
}
