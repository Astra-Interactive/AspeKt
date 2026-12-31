package ru.astrainteractive.aspekt.module.gathering.di

import com.charleskorn.kaml.Yaml
import kotlinx.serialization.modules.SerializersModule
import ru.astrainteractive.aspekt.module.gathering.file.GatheringDurationSerializer
import ru.astrainteractive.aspekt.module.gathering.file.LocalTimeSerializer
import ru.astrainteractive.aspekt.module.gathering.file.NoticeLocaleSerializer
import ru.astrainteractive.aspekt.module.gathering.file.ZoneIdSerializer
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale
import kotlin.time.Duration

internal class GatheringFormatModule {
    val yaml = Yaml(
        serializersModule = SerializersModule {
            contextual(Duration::class, GatheringDurationSerializer)
            contextual(Locale::class, NoticeLocaleSerializer)
            contextual(LocalTime::class, LocalTimeSerializer)
            contextual(ZoneId::class, ZoneIdSerializer)
        },
        configuration = Yaml.default.configuration.copy(
            encodeDefaults = true,
            strictMode = false,
            decodeEnumCaseInsensitive = true
        )
    )
}
