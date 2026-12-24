package ru.astrainteractive.aspekt.module.gathering.api

import ru.astrainteractive.aspekt.module.gathering.model.GatheringBar
import java.util.UUID

internal interface GatheringBarDisplay {
    suspend fun show(bar: GatheringBar)

    suspend fun hide()

    fun showTo(player: UUID)

    fun forget(player: UUID)

    fun clear()
}
