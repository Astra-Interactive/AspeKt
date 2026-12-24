package ru.astrainteractive.aspekt.module.duel.service

import ru.astrainteractive.aspekt.module.duel.ticket.usecase.RecoverPlayersUseCase
import ru.astrainteractive.astralibs.service.ServiceTask

internal class RecoveryServiceTask(
    private val recoverPlayersUseCase: RecoverPlayersUseCase
) : ServiceTask {
    override suspend fun execute() {
        recoverPlayersUseCase.invoke()
    }
}
