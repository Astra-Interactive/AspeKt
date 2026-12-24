package ru.astrainteractive.aspekt.module.claims.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.klibs.mikro.extensions.serialization.JUuidSerializer
import java.util.UUID

@Serializable
data class ClaimData(
    @Serializable(JUuidSerializer::class)
    @SerialName("ownerUUID")
    val ownerUUID: UUID,
    @SerialName("chunks")
    val chunks: Map<UniqueWorldKey, ClaimChunk> = emptyMap(),
    @SerialName("members")
    val members: Set<ClaimPlayer> = emptySet()
)
