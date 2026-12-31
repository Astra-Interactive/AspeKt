package ru.astrainteractive.aspekt.module.duel.di

import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.duel.arena.usecase.SetArenaPointUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.AdvanceFightUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.DisconnectPlayerUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.EndFightUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.HoldFightersUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.LeaveDuelUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.ReloadDuelsUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.StartFightUseCase
import ru.astrainteractive.aspekt.module.duel.fight.usecase.StopDuelsUseCase
import ru.astrainteractive.aspekt.module.duel.queue.usecase.CloseQueueUseCase
import ru.astrainteractive.aspekt.module.duel.queue.usecase.JoinQueueUseCase
import ru.astrainteractive.aspekt.module.duel.queue.usecase.SelectNextPairUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.AdmitPlayerUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.ForgetStrayItemUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.RecoverPlayersUseCase
import ru.astrainteractive.aspekt.module.duel.ticket.usecase.TrackStrayItemUseCase
import ru.astrainteractive.aspekt.module.pvpguard.api.di.PvpGuardModule
import kotlin.time.Clock

internal class DuelUseCaseModule(
    coreModule: CoreModule,
    duelDataModule: DuelDataModule,
    pvpGuardModule: PvpGuardModule
) {
    val setArenaPointUseCase = SetArenaPointUseCase(
        duelConfigurationRepository = duelDataModule.duelConfigurationRepository,
        ioDispatcher = coreModule.dispatchers.IO
    )
    val joinQueueUseCase = JoinQueueUseCase(
        duelConfigurationRepository = duelDataModule.duelConfigurationRepository,
        winRepository = duelDataModule.winRepository,
        queueCache = duelDataModule.queueCache,
        fightCache = duelDataModule.fightCache,
        ticketRepository = duelDataModule.ticketRepository,
        fighterGateway = duelDataModule.fighterGateway
    )
    val closeQueueUseCase = CloseQueueUseCase(
        duelConfigurationRepository = duelDataModule.duelConfigurationRepository,
        winRepository = duelDataModule.winRepository,
        queueCache = duelDataModule.queueCache,
        duelNotifier = duelDataModule.duelNotifier
    )
    val selectNextPairUseCase = SelectNextPairUseCase(
        queueCache = duelDataModule.queueCache,
        fightCache = duelDataModule.fightCache,
        ticketRepository = duelDataModule.ticketRepository,
        fighterGateway = duelDataModule.fighterGateway,
        duelNotifier = duelDataModule.duelNotifier
    )
    val startFightUseCase = StartFightUseCase(
        duelConfigurationRepository = duelDataModule.duelConfigurationRepository,
        queueCache = duelDataModule.queueCache,
        fightCache = duelDataModule.fightCache,
        arenaTransfer = duelDataModule.arenaTransfer,
        allowedPairCache = pvpGuardModule.allowedPairCache,
        duelNotifier = duelDataModule.duelNotifier,
        clock = Clock.System
    )
    val holdFightersUseCase = HoldFightersUseCase(
        fightCache = duelDataModule.fightCache,
        fighterGateway = duelDataModule.fighterGateway
    )
    val advanceFightUseCase = AdvanceFightUseCase(
        fightCache = duelDataModule.fightCache,
        fighterGateway = duelDataModule.fighterGateway,
        duelNotifier = duelDataModule.duelNotifier,
        clock = Clock.System
    )
    val endFightUseCase = EndFightUseCase(
        fightCache = duelDataModule.fightCache,
        winRepository = duelDataModule.winRepository,
        fighterGateway = duelDataModule.fighterGateway,
        arenaTransfer = duelDataModule.arenaTransfer,
        allowedPairCache = pvpGuardModule.allowedPairCache,
        duelNotifier = duelDataModule.duelNotifier
    )
    val leaveDuelUseCase = LeaveDuelUseCase(
        fightCache = duelDataModule.fightCache,
        queueCache = duelDataModule.queueCache,
        clock = Clock.System
    )
    val disconnectPlayerUseCase = DisconnectPlayerUseCase(
        queueCache = duelDataModule.queueCache,
        fightCache = duelDataModule.fightCache,
        fighterGateway = duelDataModule.fighterGateway,
        arenaTransfer = duelDataModule.arenaTransfer,
        clock = Clock.System
    )
    val stopDuelsUseCase = StopDuelsUseCase(
        fightCache = duelDataModule.fightCache,
        queueCache = duelDataModule.queueCache,
        duelNotifier = duelDataModule.duelNotifier
    )
    val reloadDuelsUseCase = ReloadDuelsUseCase(
        duelConfigurationRepository = duelDataModule.duelConfigurationRepository,
        winRepository = duelDataModule.winRepository,
        fightCache = duelDataModule.fightCache
    )
    val recoverPlayersUseCase = RecoverPlayersUseCase(
        ticketRepository = duelDataModule.ticketRepository,
        fightCache = duelDataModule.fightCache,
        arenaTransfer = duelDataModule.arenaTransfer
    )
    val admitPlayerUseCase = AdmitPlayerUseCase(
        duelConfigurationRepository = duelDataModule.duelConfigurationRepository,
        ticketRepository = duelDataModule.ticketRepository,
        fighterGateway = duelDataModule.fighterGateway,
        arenaTransfer = duelDataModule.arenaTransfer
    )
    val trackStrayItemUseCase = TrackStrayItemUseCase(duelDataModule.ticketRepository)
    val forgetStrayItemUseCase = ForgetStrayItemUseCase(duelDataModule.ticketRepository)
}
