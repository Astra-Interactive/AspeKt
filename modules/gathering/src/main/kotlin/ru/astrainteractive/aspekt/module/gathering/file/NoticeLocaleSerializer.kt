package ru.astrainteractive.aspekt.module.gathering.file

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import ru.astrainteractive.aspekt.module.gathering.util.parseNoticeLocale
import ru.astrainteractive.astralibs.localization.locale.MinecraftLocaleSerializer
import java.util.Locale

internal object NoticeLocaleSerializer : KSerializer<Locale> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("GatheringNoticeLocale", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Locale) {
        MinecraftLocaleSerializer.serialize(encoder, value)
    }

    override fun deserialize(decoder: Decoder): Locale {
        return parseNoticeLocale(decoder.decodeString()).getOrElse { t -> throw SerializationException(t.message, t) }
    }
}
