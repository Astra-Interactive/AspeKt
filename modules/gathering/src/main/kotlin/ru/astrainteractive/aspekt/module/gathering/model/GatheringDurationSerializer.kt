package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import ru.astrainteractive.klibs.mikro.extensions.serialization.DurationSerializer
import kotlin.time.Duration

internal object GatheringDurationSerializer : KSerializer<Duration> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("GatheringDuration", PrimitiveKind.STRING)

    fun toDurationOrNull(raw: String): Duration? {
        val text = raw.trim().lowercase()
        if (!text.matches(Gathering.DURATION_PATTERN)) return null
        return DurationSerializer.toDuration(text)
    }

    override fun serialize(encoder: Encoder, value: Duration) {
        encoder.encodeString(value.toString().replace(" ", ""))
    }

    override fun deserialize(decoder: Decoder): Duration {
        val raw = decoder.decodeString()
        return toDurationOrNull(raw)
            ?: throw SerializationException("'$raw' is not a duration, write it like 1h30m")
    }
}
