package ru.astrainteractive.aspekt.module.duel.di

import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.core.listener.FlowEventListener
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
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

internal class DuelEventModule(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule,
    duelDataModule: DuelDataModule,
    duelUseCaseModule: DuelUseCaseModule
) {
    private val listeners = listOf(
        DuelSessionListener(
            admitPlayerUseCase = duelUseCaseModule.admitPlayerUseCase,
            disconnectPlayerUseCase = duelUseCaseModule.disconnectPlayerUseCase,
            mainScope = coreModule.mainScope,
            plugin = bukkitCoreModule.plugin
        ),
        FightDamageListener(
            fightCache = duelDataModule.fightCache,
            ticketRepository = duelDataModule.ticketRepository,
            strayItemGateway = duelDataModule.strayItemGateway,
            mainScope = coreModule.mainScope,
            plugin = bukkitCoreModule.plugin
        ),
        FightItemListener(
            fightCache = duelDataModule.fightCache,
            ticketRepository = duelDataModule.ticketRepository,
            mainScope = coreModule.mainScope,
            plugin = bukkitCoreModule.plugin
        ),
        FightMovementListener(
            fightCache = duelDataModule.fightCache,
            mainScope = coreModule.mainScope,
            plugin = bukkitCoreModule.plugin
        ),
        FightGameModeListener(
            fightCache = duelDataModule.fightCache,
            mainScope = coreModule.mainScope,
            plugin = bukkitCoreModule.plugin
        ),
        FightInteractionListener(
            fightCache = duelDataModule.fightCache,
            mainScope = coreModule.mainScope,
            plugin = bukkitCoreModule.plugin
        ),
        FightBlockListener(
            fightCache = duelDataModule.fightCache,
            mainScope = coreModule.mainScope,
            plugin = bukkitCoreModule.plugin
        ),
        FightInterferenceListener(
            fightCache = duelDataModule.fightCache,
            mainScope = coreModule.mainScope,
            plugin = bukkitCoreModule.plugin
        ),
        FightCommandListener(
            fightCache = duelDataModule.fightCache,
            duelNotifier = duelDataModule.duelNotifier,
            mainScope = coreModule.mainScope,
            plugin = bukkitCoreModule.plugin
        ),
        StrayItemListener(
            ticketRepository = duelDataModule.ticketRepository,
            trackStrayItemUseCase = duelUseCaseModule.trackStrayItemUseCase,
            forgetStrayItemUseCase = duelUseCaseModule.forgetStrayItemUseCase,
            mainScope = coreModule.mainScope,
            plugin = bukkitCoreModule.plugin
        )
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = { listeners.forEach(FlowEventListener::onEnable) },
        onDisable = { listeners.forEach(FlowEventListener::onDisable) }
    )
}
