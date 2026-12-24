package ru.astrainteractive.aspekt.module.newbee.api

import java.util.UUID
import kotlin.time.Duration

internal interface NewBeePermission {
    fun grant(playerUuid: UUID, permissions: List<String>, duration: Duration): Boolean

    fun revoke(playerUuid: UUID)

    fun revokeAll()
}
