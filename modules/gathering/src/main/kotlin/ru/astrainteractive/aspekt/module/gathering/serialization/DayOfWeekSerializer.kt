@file:Suppress("KindShape")

package ru.astrainteractive.aspekt.module.gathering.serialization

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.DayOfWeek

internal object DayOfWeekSerializer : KSerializer<DayOfWeek> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("GatheringDayOfWeek", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: DayOfWeek) {
        encoder.encodeString(value.name)
    }

    override fun deserialize(decoder: Decoder): DayOfWeek {
        val raw = decoder.decodeString()
        return DayOfWeek.entries.firstOrNull { entry -> entry.name.equals(raw.trim(), ignoreCase = true) }
            ?: throw SerializationException("'$raw' is not a day, write it like SUNDAY")
    }
}
