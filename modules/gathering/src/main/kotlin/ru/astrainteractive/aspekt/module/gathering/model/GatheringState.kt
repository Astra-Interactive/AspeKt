@file:UseSerializers(DurationSerializer::class, KInstantSerializer::class)

package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import ru.astrainteractive.klibs.mikro.extensions.serialization.DurationSerializer
import ru.astrainteractive.klibs.mikro.extensions.serialization.KInstantSerializer
import kotlin.time.Duration
import kotlin.time.Instant

@Serializable
internal data class GatheringState(
    @SerialName("running")
    val running: RunningGathering? = null,
    @SerialName("finished")
    val finished: Map<GatheringId, Instant> = emptyMap(),
    @SerialName("announced")
    val announced: Map<GatheringId, AnnouncedOccurrence> = emptyMap()
) {
    @Serializable
    data class AnnouncedOccurrence(
        @SerialName("start")
        val start: Instant,
        @SerialName("before")
        val before: Duration
    )
}
