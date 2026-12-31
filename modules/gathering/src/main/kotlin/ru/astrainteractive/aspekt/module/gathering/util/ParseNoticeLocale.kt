package ru.astrainteractive.aspekt.module.gathering.util

import ru.astrainteractive.aspekt.module.gathering.model.GatheringLocaleError
import ru.astrainteractive.aspekt.module.gathering.model.GatheringSettings
import ru.astrainteractive.astralibs.localization.locale.MinecraftLocaleSerializer
import java.util.Locale

internal fun parseNoticeLocale(raw: String): Result<Locale> {
    val locale = MinecraftLocaleSerializer.parse(raw) ?: return Result.success(Locale.ROOT)
    if (!raw.trim().matches(GatheringSettings.LANGUAGE_CODE_PATTERN)) {
        return Result.failure(GatheringLocaleError("'$raw' is not a language code, write it like ru_ru"))
    }
    return Result.success(locale)
}
