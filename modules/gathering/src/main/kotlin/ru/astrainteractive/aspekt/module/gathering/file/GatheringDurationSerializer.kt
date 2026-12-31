package ru.astrainteractive.aspekt.module.gathering.file

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import ru.astrainteractive.aspekt.module.gathering.util.parseDuration
import kotlin.time.Duration

internal object GatheringDurationSerializer : KSerializer<Duration> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("GatheringDuration", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Duration) {
        encoder.encodeString(value.toString().replace(" ", ""))
    }

    override fun deserialize(decoder: Decoder): Duration {
        return parseDuration(decoder.decodeString()).getOrElse { t -> throw SerializationException(t.message, t) }
    }
}
