@file:Suppress("KindShape")

package ru.astrainteractive.aspekt.module.gathering.serialization

import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlin.time.Duration

internal object GatheringDurationListSerializer :
    KSerializer<List<Duration>> by ListSerializer(GatheringDurationSerializer)
