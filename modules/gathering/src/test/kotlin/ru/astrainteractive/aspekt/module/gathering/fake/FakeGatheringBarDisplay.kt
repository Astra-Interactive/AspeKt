package ru.astrainteractive.aspekt.module.gathering.fake

import ru.astrainteractive.aspekt.module.gathering.api.GatheringBarDisplay
import ru.astrainteractive.aspekt.module.gathering.model.GatheringBar
import java.util.UUID

internal class FakeGatheringBarDisplay : GatheringBarDisplay {
    var bar: GatheringBar? = null
        private set

    override suspend fun show(bar: GatheringBar) {
        this.bar = bar
    }

    override suspend fun hide() {
        bar = null
    }

    override fun showTo(player: UUID) = Unit

    override fun forget(player: UUID) = Unit

    override fun clear() {
        bar = null
    }
}
