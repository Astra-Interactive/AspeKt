package ru.astrainteractive.aspekt.module.claims.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ClaimChunk(
    @SerialName("x")
    val x: Int,
    @SerialName("z")
    val z: Int,
    @SerialName("worldName")
    val worldName: String,
    @SerialName("flags")
    val flags: Map<ChunkFlag, Boolean>,
    @SerialName("chunkKey")
    val chunkKey: Long,
)
