package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.DateTimeException
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.time.Instant
import kotlin.time.toJavaInstant

internal object TimeFormatSerializer : KSerializer<String> {
    private val sampleStart = Instant.parse("2026-09-30T23:59:00Z").toJavaInstant().atZone(ZoneOffset.UTC)

    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("GatheringTimeFormat", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: String) {
        encoder.encodeString(value)
    }

    override fun deserialize(decoder: Decoder): String {
        val raw = decoder.decodeString()
        runCatching { DateTimeFormatter.ofPattern(raw).format(sampleStart) }.onFailure { t ->
            val message = when (t) {
                is IllegalArgumentException -> "'$raw' is not a date and time format: ${t.message}"
                is DateTimeException -> "'$raw' cannot show a date and time: ${t.message}"
                else -> "Could not read the date and time format '$raw': $t"
            }
            throw SerializationException(message, t)
        }
        return raw
    }
}
