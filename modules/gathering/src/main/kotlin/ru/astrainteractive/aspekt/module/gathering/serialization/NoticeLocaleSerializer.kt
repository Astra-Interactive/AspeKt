@file:Suppress("KindShape")

package ru.astrainteractive.aspekt.module.gathering.serialization

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import ru.astrainteractive.astralibs.localization.locale.MinecraftLocaleSerializer
import java.util.Locale

internal object NoticeLocaleSerializer : KSerializer<Locale> {
    private val PATTERN = Regex("[A-Za-z]{2,4}(_[A-Za-z]{2,4})?")

    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("GatheringNoticeLocale", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Locale) {
        MinecraftLocaleSerializer.serialize(encoder, value)
    }

    override fun deserialize(decoder: Decoder): Locale {
        val raw = decoder.decodeString()
        val locale = MinecraftLocaleSerializer.parse(raw) ?: return Locale.ROOT
        if (!raw.trim().matches(PATTERN)) {
            throw SerializationException("'$raw' is not a language code, write it like ru_ru")
        }
        return locale
    }
}
