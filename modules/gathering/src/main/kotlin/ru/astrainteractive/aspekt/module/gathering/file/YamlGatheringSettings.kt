package ru.astrainteractive.aspekt.module.gathering.file

import com.charleskorn.kaml.YamlNode
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.aspekt.module.gathering.model.EarlyStartPolicy
import ru.astrainteractive.aspekt.module.gathering.model.MissedAnnouncementPolicy
import ru.astrainteractive.aspekt.module.gathering.model.OverlapPolicy

@Serializable
internal data class YamlGatheringSettings(
    @SerialName("tick_interval")
    val tickInterval: String = "1s",
    @SerialName("missed_after")
    val missedAfter: String = "1m",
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
    val noticeCommandsLocale: String? = null,
    @SerialName("restart_after_stop")
    val isRestartedAfterStop: Boolean = false,
    @SerialName("early_start")
    val earlyStart: EarlyStartPolicy = EarlyStartPolicy.OWN_DURATION,
    @SerialName("early_start_window")
    val earlyStartWindow: String = "3h",
    @SerialName("manual_overlap")
    val overlap: OverlapPolicy = OverlapPolicy.REFUSE,
    @SerialName("time_format")
    val timeFormat: String = "HH:mm",
    @SerialName("date_time_format")
    val dateTimeFormat: String = "dd.MM HH:mm",
    @SerialName("gatherings")
    val gatherings: Map<String, YamlNode>? = emptyMap()
)
