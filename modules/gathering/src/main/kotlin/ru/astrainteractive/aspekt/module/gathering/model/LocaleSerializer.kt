package ru.astrainteractive.aspekt.module.gathering.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import ru.astrainteractive.astralibs.localization.locale.MinecraftLocaleSerializer
import java.util.Locale

internal object LocaleSerializer : KSerializer<Locale> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("GatheringLocale", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Locale) {
        MinecraftLocaleSerializer.serialize(encoder, value)
    }

    override fun deserialize(decoder: Decoder): Locale {
        val raw = decoder.decodeString()
        val locale = MinecraftLocaleSerializer.parse(raw) ?: return Locale.ROOT
        if (!raw.trim().matches(GatheringSettings.LANGUAGE_CODE_PATTERN)) {
            throw SerializationException("'$raw' is not a language code, write it like ru_ru")
        }
        return locale
    }
}
