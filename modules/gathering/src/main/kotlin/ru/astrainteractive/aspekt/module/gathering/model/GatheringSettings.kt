package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import ru.astrainteractive.aspekt.module.gathering.serialization.GatheringDurationSerializer
import ru.astrainteractive.aspekt.module.gathering.serialization.NoticeLocaleSerializer
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Serializable
internal data class GatheringSettings(
    @SerialName("tick_interval")
    @Serializable(with = GatheringDurationSerializer::class)
    val tickInterval: Duration = 1.seconds,
    @SerialName("missed_after")
    @Serializable(with = GatheringDurationSerializer::class)
    val missedAfter: Duration = 1.minutes,
    @SerialName("missed_announcements")
    val missedAnnouncements: MissedAnnouncementPolicy = MissedAnnouncementPolicy.SINGLE,
    @SerialName("missed_announcements_wait_for_players")
    val isWaitingForPlayers: Boolean = true,
    @SerialName("start_message")
    val isStartMessageSent: Boolean = true,
    @SerialName("end_message")
    val isEndMessageSent: Boolean = false,
    @SerialName("notice_commands")
    val noticeCommands: List<String>? = emptyList(),
    @SerialName("notice_commands_locale")
    @Serializable(with = NoticeLocaleSerializer::class)
    val noticeCommandsLocale: Locale? = null,
    @SerialName("restart_after_stop")
    val isRestartedAfterStop: Boolean = false,
    @SerialName("early_start")
    val earlyStart: EarlyStartPolicy = EarlyStartPolicy.OWN_DURATION,
    @SerialName("early_start_window")
    @Serializable(with = GatheringDurationSerializer::class)
    val earlyStartWindow: Duration = 3.hours,
    @SerialName("manual_overlap")
    val overlap: OverlapPolicy = OverlapPolicy.REFUSE,
    @SerialName("time_format")
    val timeFormat: String = "HH:mm",
    @SerialName("date_time_format")
    val dateTimeFormat: String = "dd.MM HH:mm",
    @SerialName("gatherings")
    val gatherings: Map<GatheringId, Gathering> = emptyMap(),
    @Transient
    val invalidIds: Set<GatheringId> = emptySet()
) {
    companion object {
        val ALLOWED_TICK_INTERVAL = 1.seconds..1.minutes
        val ALLOWED_WINDOW = Duration.ZERO..Gathering.ALLOWED_DURATION.endInclusive
    }
}
