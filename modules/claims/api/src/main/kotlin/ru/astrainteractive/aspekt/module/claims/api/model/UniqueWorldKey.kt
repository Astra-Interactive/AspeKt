package ru.astrainteractive.aspekt.module.claims.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@JvmInline
@Serializable
value class UniqueWorldKey(
    @SerialName("key")
    val key: String
)
