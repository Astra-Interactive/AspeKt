package ru.astrainteractive.aspekt.module.gathering.file

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarColor
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBarStyle
import ru.astrainteractive.astralibs.localization.text.LocalizedText

@Serializable
internal data class YamlGathering(
    @SerialName("name")
    val name: LocalizedText,
    @SerialName("bar_text")
    val barText: LocalizedText,
    @SerialName("bar_color")
    val barColor: GatheringBarColor = GatheringBarColor.BLUE,
    @SerialName("bar_style")
    val barStyle: GatheringBarStyle = GatheringBarStyle.PROGRESS,
    @SerialName("bar_drains")
    val isBarDraining: Boolean = true,
    @SerialName("duration")
    val duration: String,
    @SerialName("schedule")
    val schedule: Schedule? = null,
    @SerialName("announce_before")
    val announceBefore: List<String> = listOf(
        "1d",
        "1h",
        "10m"
    )
) {
    @Serializable
    data class Schedule(
        @SerialName("day")
        val day: String,
        @SerialName("time")
        val time: String,
        @SerialName("time_zone")
        val timeZone: String
    )
}
