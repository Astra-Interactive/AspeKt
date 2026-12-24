package ru.astrainteractive.aspekt.module.gathering.service

import ru.astrainteractive.aspekt.module.gathering.usecase.AdvanceGatheringUseCase
import ru.astrainteractive.astralibs.service.ServiceTask
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class GatheringServiceTask(
    private val advanceGatheringUseCase: AdvanceGatheringUseCase
) : ServiceTask,
    Logger by JUtiltLogger("AspeKt-GatheringServiceTask") {
    private var lastFailure: String? = null

    override suspend fun execute() {
        val failure = advanceGatheringUseCase.invoke().exceptionOrNull()?.message
        if (failure != null && failure != lastFailure) error { failure }
        lastFailure = failure
    }
}
