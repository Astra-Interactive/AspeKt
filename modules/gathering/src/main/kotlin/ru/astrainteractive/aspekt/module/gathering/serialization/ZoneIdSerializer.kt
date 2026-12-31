@file:Suppress("KindShape")

package ru.astrainteractive.aspekt.module.gathering.serialization

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.DateTimeException
import java.time.ZoneId

internal object ZoneIdSerializer : KSerializer<ZoneId> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("GatheringZoneId", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: ZoneId) {
        encoder.encodeString(value.id)
    }

    override fun deserialize(decoder: Decoder): ZoneId {
        val raw = decoder.decodeString()
        return runCatching { ZoneId.of(raw.trim()) }.getOrElse { t ->
            val message = when (t) {
                is DateTimeException -> "'$raw' is not a time zone, write it like Europe/Moscow"
                else -> "Could not read the time zone '$raw': $t"
            }
            throw SerializationException(message, t)
        }
    }
}
