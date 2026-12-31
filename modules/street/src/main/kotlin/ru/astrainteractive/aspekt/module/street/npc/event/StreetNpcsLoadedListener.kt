package ru.astrainteractive.aspekt.module.street.npc.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ru.astrainteractive.aspekt.module.street.npc.api.StreetNpcGateway
import ru.astrainteractive.aspekt.module.street.npc.usecase.SyncStreetNpcsUseCase

internal class StreetNpcsLoadedListener(
    private val npcGateway: StreetNpcGateway,
    private val syncStreetNpcsUseCase: SyncStreetNpcsUseCase,
    private val mainScope: CoroutineScope
) {
    fun onEnable() {
        npcGateway.loadedEvents
            .onEach { syncStreetNpcsUseCase.invoke() }
            .launchIn(mainScope)
    }
}
