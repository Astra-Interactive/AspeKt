package ru.astrainteractive.aspekt.module.street.npc.service

import ru.astrainteractive.aspekt.module.street.npc.usecase.SyncStreetNpcsUseCase
import ru.astrainteractive.astralibs.service.ServiceTask

internal class StreetNpcServiceTask(
    private val syncStreetNpcsUseCase: SyncStreetNpcsUseCase
) : ServiceTask {
    override suspend fun execute() {
        syncStreetNpcsUseCase.invoke()
    }
}
