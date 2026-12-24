package ru.astrainteractive.aspekt.module.duel.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.module.duel.event.DuelSessionListener
import ru.astrainteractive.aspekt.module.duel.fight.event.FightBlockListener
import ru.astrainteractive.aspekt.module.duel.fight.event.FightCommandListener
import ru.astrainteractive.aspekt.module.duel.fight.event.FightDamageListener
import ru.astrainteractive.aspekt.module.duel.fight.event.FightGameModeListener
import ru.astrainteractive.aspekt.module.duel.fight.event.FightInteractionListener
import ru.astrainteractive.aspekt.module.duel.fight.event.FightInterferenceListener
import ru.astrainteractive.aspekt.module.duel.fight.event.FightItemListener
import ru.astrainteractive.aspekt.module.duel.fight.event.FightMovementListener
import ru.astrainteractive.aspekt.module.duel.ticket.event.StrayItemListener
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

internal class DuelEventModule(
    bukkitCoreModule: BukkitCoreModule,
    duelDataModule: DuelDataModule,
    duelUseCaseModule: DuelUseCaseModule
) {
    private val listeners = listOf<EventListener>(
        DuelSessionListener(
            admitPlayerUseCase = duelUseCaseModule.admitPlayerUseCase,
            disconnectPlayerUseCase = duelUseCaseModule.disconnectPlayerUseCase
        ),
        FightDamageListener(
            fightCache = duelDataModule.fightCache,
            ticketRepository = duelDataModule.ticketRepository,
            strayItemGateway = duelDataModule.strayItemGateway
        ),
        FightItemListener(
            fightCache = duelDataModule.fightCache,
            ticketRepository = duelDataModule.ticketRepository
        ),
        FightMovementListener(duelDataModule.fightCache),
        FightGameModeListener(duelDataModule.fightCache),
        FightInteractionListener(duelDataModule.fightCache),
        FightBlockListener(duelDataModule.fightCache),
        FightInterferenceListener(duelDataModule.fightCache),
        FightCommandListener(
            fightCache = duelDataModule.fightCache,
            duelNotifier = duelDataModule.duelNotifier
        ),
        StrayItemListener(
            ticketRepository = duelDataModule.ticketRepository,
            trackStrayItemUseCase = duelUseCaseModule.trackStrayItemUseCase,
            forgetStrayItemUseCase = duelUseCaseModule.forgetStrayItemUseCase
        )
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = { listeners.forEach { listener -> listener.onEnable(bukkitCoreModule.plugin) } },
        onDisable = { listeners.forEach(EventListener::onDisable) }
    )
}
