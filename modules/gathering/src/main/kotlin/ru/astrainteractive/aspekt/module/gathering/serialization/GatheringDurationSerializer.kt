@file:Suppress("KindShape")

package ru.astrainteractive.aspekt.module.gathering.serialization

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
    private val PATTERN = Regex("(\\d{1,6}[wdhms])+")

    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("GatheringDuration", PrimitiveKind.STRING)

    fun parse(raw: String): Result<Duration> {
        val text = raw.trim().lowercase()
        if (!text.matches(PATTERN)) {
            return Result.failure(SerializationException("'$raw' is not a duration, write it like 1h30m"))
        }
        return Result.success(DurationSerializer.toDuration(text))
    }

    override fun serialize(encoder: Encoder, value: Duration) {
        encoder.encodeString(value.toString().replace(" ", ""))
    }

    override fun deserialize(decoder: Decoder): Duration {
        return parse(decoder.decodeString()).getOrElse { t -> throw t }
    }
}
