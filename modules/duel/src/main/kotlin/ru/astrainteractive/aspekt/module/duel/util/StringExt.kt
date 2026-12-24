package ru.astrainteractive.aspekt.module.duel.util

import java.util.UUID

internal fun String.findUuid(): UUID? {
    return runCatching { UUID.fromString(this) }
        .getOrNull()
        ?.takeIf { uuid -> uuid.toString() == this }
}
