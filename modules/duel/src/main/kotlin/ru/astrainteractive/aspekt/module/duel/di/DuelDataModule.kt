package ru.astrainteractive.aspekt.module.duel.di

import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.module.duel.api.DuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.api.DuelNotifier
import ru.astrainteractive.aspekt.module.duel.api.WinRepository
import ru.astrainteractive.aspekt.module.duel.bukkit.BukkitDuelNotifier
import ru.astrainteractive.aspekt.module.duel.fight.api.ArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.api.FightCache
import ru.astrainteractive.aspekt.module.duel.fight.api.FighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.bukkit.BukkitArenaTransfer
import ru.astrainteractive.aspekt.module.duel.fight.bukkit.BukkitFighterGateway
import ru.astrainteractive.aspekt.module.duel.fight.bukkit.EssentialsGodModeReader
import ru.astrainteractive.aspekt.module.duel.fight.memory.InMemoryFightCache
import ru.astrainteractive.aspekt.module.duel.file.AtomicTextFile
import ru.astrainteractive.aspekt.module.duel.file.FileDuelConfigurationRepository
import ru.astrainteractive.aspekt.module.duel.file.FileWinRepository
import ru.astrainteractive.aspekt.module.duel.file.QueuedTextFile
import ru.astrainteractive.aspekt.module.duel.queue.api.QueueCache
import ru.astrainteractive.aspekt.module.duel.queue.memory.InMemoryQueueCache
import ru.astrainteractive.aspekt.module.duel.ticket.api.StrayItemGateway
import ru.astrainteractive.aspekt.module.duel.ticket.api.TicketRepository
import ru.astrainteractive.aspekt.module.duel.ticket.bukkit.BukkitStrayItemGateway
import ru.astrainteractive.aspekt.module.duel.ticket.bukkit.BukkitTicketRepository
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

internal class DuelDataModule(coreModule: CoreModule) {
    private val configurationTextFile = QueuedTextFile(
        atomicTextFile = AtomicTextFile(DuelModule.resolveConfigurationFile(coreModule.dataFolder)),
        ioScope = coreModule.ioScope
    )
    private val winTextFile = QueuedTextFile(
        atomicTextFile = AtomicTextFile(coreModule.dataFolder.resolve("duel_wins.yml")),
        ioScope = coreModule.ioScope,
        shouldKeepFailedText = true
    )
    val duelConfigurationRepository: DuelConfigurationRepository = FileDuelConfigurationRepository(
        queuedTextFile = configurationTextFile,
        stringFormat = coreModule.yamlFormat
    )
    val winRepository: WinRepository = FileWinRepository(
        queuedTextFile = winTextFile,
        stringFormat = coreModule.yamlFormat
    )
    val queueCache: QueueCache = InMemoryQueueCache()
    val fightCache: FightCache = InMemoryFightCache()
    val ticketRepository: TicketRepository = BukkitTicketRepository(coreModule.jsonStringFormat)
    val strayItemGateway: StrayItemGateway = BukkitStrayItemGateway(ticketRepository)
    val fighterGateway: FighterGateway = BukkitFighterGateway(
        essentialsGodModeReader = EssentialsGodModeReader(),
        ticketRepository = ticketRepository
    )
    val arenaTransfer: ArenaTransfer = BukkitArenaTransfer(
        ticketRepository = ticketRepository,
        fighterGateway = fighterGateway,
        strayItemGateway = strayItemGateway
    )
    val duelNotifier: DuelNotifier = BukkitDuelNotifier(coreModule.translationKrate)

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onDisable = {
            configurationTextFile.awaitWrites()
            winTextFile.awaitWrites()
        }
    )
}
