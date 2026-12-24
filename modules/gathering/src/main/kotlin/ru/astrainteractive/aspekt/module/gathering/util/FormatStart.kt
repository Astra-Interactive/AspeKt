package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringOccurrence
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import kotlin.time.Instant
import kotlin.time.toJavaInstant

internal fun formatStart(occurrence: GatheringOccurrence, settings: GatheringSettings, now: Instant): String {
    val start = occurrence.start.toJavaInstant().atZone(occurrence.timeZone)
    val today = now.toJavaInstant().atZone(occurrence.timeZone).toLocalDate()
    val format = if (start.toLocalDate() == today) settings.timeFormat else settings.dateTimeFormat
    return runCatching { format.format(start) }.getOrElse { _ -> start.toLocalDateTime().toString() }
}
