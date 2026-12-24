package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.klibs.mikro.extensions.serialization.DurationSerializer
import ru.astrainteractive.klibs.mikro.extensions.serialization.KInstantSerializer
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@Serializable
internal data class RunningGathering(
    @SerialName("id")
    val id: GatheringId,
    @SerialName("started_at")
    @Serializable(with = KInstantSerializer::class)
    val startedAt: Instant,
    @SerialName("counted_from")
    @Serializable(with = KInstantSerializer::class)
    val countedFrom: Instant,
    @SerialName("duration")
    @Serializable(with = DurationSerializer::class)
    val duration: Duration,
    @SerialName("is_duration_overridden")
    val isDurationOverridden: Boolean,
    @SerialName("is_scheduled")
    val isScheduled: Boolean
) {
    companion object {
        val ALLOWED_CLOCK_CORRECTION = 5.minutes
    }
}
