package ru.astrainteractive.aspekt.module.jail.util

import ru.astrainteractive.aspekt.module.jail.model.JailInmate
import java.util.UUID
import kotlin.time.Instant

internal val JailInmate.playerUuid: UUID?
    get() = runCatching { UUID.fromString(uuid) }.getOrNull()

internal fun JailInmate.isSentenceOver(now: Instant): Boolean {
    return now.minus(start) > duration
}
