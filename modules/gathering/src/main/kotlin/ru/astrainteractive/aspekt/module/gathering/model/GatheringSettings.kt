package ru.astrainteractive.aspekt.module.gathering.model

import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Duration

internal data class GatheringSettings(
    val tickInterval: Duration,
    val missedAfter: Duration,
    val missedAnnouncements: MissedAnnouncementPolicy,
    val isWaitingForPlayers: Boolean,
    val isStartMessageSent: Boolean,
    val isEndMessageSent: Boolean,
    val noticeCommands: List<String>,
    val noticeCommandsLocale: Locale,
    val isRestartedAfterStop: Boolean,
    val earlyStart: EarlyStartPolicy,
    val earlyStartWindow: Duration,
    val overlap: OverlapPolicy,
    val timeFormat: DateTimeFormatter,
    val dateTimeFormat: DateTimeFormatter,
    val gatherings: List<Gathering>,
    val invalidIds: Set<GatheringId>
) {
    companion object {
        val LANGUAGE_CODE_PATTERN = Regex("[A-Za-z]{2,4}(_[A-Za-z]{2,4})?")
    }
}
