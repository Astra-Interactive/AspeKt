package ru.astrainteractive.aspekt.di

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer
import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.core.di.ModuleEntry
import ru.astrainteractive.aspekt.core.di.ModulesLifecycle
import ru.astrainteractive.aspekt.core.util.readOrCreate
import ru.astrainteractive.aspekt.inventorysort.di.InventorySortModule
import ru.astrainteractive.aspekt.invisibleitemframes.di.InvisibleItemFrameModule
import ru.astrainteractive.aspekt.module.antiswear.di.AntiSwearModule
import ru.astrainteractive.aspekt.module.autocrop.di.AutoCropModule
import ru.astrainteractive.aspekt.module.broadcast.di.AutoBroadcastModule
import ru.astrainteractive.aspekt.module.chatgame.di.ChatGameModule
import ru.astrainteractive.aspekt.module.claims.bukkit.di.BukkitClaimModule
import ru.astrainteractive.aspekt.module.duel.di.DuelModule
import ru.astrainteractive.aspekt.module.gathering.di.GatheringModule
import ru.astrainteractive.aspekt.module.jail.di.JailModule
import ru.astrainteractive.aspekt.module.menu.di.MenuModule
import ru.astrainteractive.aspekt.module.moneyadvancement.di.MoneyAdvancementModule
import ru.astrainteractive.aspekt.module.moneydrop.di.MoneyDropModule
import ru.astrainteractive.aspekt.module.newbee.di.NewBeeModule
import ru.astrainteractive.aspekt.module.oregeneration.di.OreGenerationModule
import ru.astrainteractive.aspekt.module.playtimereward.di.PlaytimeRewardModule
import ru.astrainteractive.aspekt.module.pvpguard.api.di.PvpGuardModule
import ru.astrainteractive.aspekt.module.pvpguard.bukkit.di.BukkitPvpGuardModule
import ru.astrainteractive.aspekt.module.restrictions.di.RestrictionModule
import ru.astrainteractive.aspekt.module.sethome.api.di.SetHomeModule
import ru.astrainteractive.aspekt.module.sit.di.SitModule
import ru.astrainteractive.aspekt.module.street.di.StreetModule
import ru.astrainteractive.aspekt.module.treecapitator.di.TreeCapitatorModule
import ru.astrainteractive.astralibs.lifecycle.Lifecycle

internal class FeatureModules(
    coreModule: CoreModule,
    bukkitCoreModule: BukkitCoreModule
) {
    private val pvpGuardModule = PvpGuardModule()

    private val entries: List<ModuleEntry<ModulesConfiguration>> = listOf(
        ModuleEntry(
            name = "menu",
            enabledSelector = ModulesConfiguration::menu,
            lifecycleFactory = { MenuModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "broadcast",
            enabledSelector = ModulesConfiguration::broadcast,
            lifecycleFactory = { AutoBroadcastModule(coreModule).lifecycle }
        ),
        ModuleEntry(
            name = "sit",
            enabledSelector = ModulesConfiguration::sit,
            lifecycleFactory = { SitModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "claims",
            enabledSelector = ModulesConfiguration::claims,
            lifecycleFactory = {
                BukkitClaimModule(coreModule = coreModule, bukkitCoreModule = bukkitCoreModule).lifecycle
            }
        ),
        ModuleEntry(
            name = "money_drop",
            enabledSelector = ModulesConfiguration::moneyDrop,
            lifecycleFactory = { MoneyDropModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "playtime_reward",
            enabledSelector = ModulesConfiguration::playtimeReward,
            lifecycleFactory = { PlaytimeRewardModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "auto_crop",
            enabledSelector = ModulesConfiguration::autoCrop,
            lifecycleFactory = { AutoCropModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "newbee",
            enabledSelector = ModulesConfiguration::newbee,
            lifecycleFactory = { NewBeeModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "antiswear",
            enabledSelector = ModulesConfiguration::antiswear,
            lifecycleFactory = { AntiSwearModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "money_advancements",
            enabledSelector = ModulesConfiguration::moneyAdvancements,
            lifecycleFactory = { MoneyAdvancementModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "chat_game",
            enabledSelector = ModulesConfiguration::chatGame,
            lifecycleFactory = { ChatGameModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "tree_capitator",
            enabledSelector = ModulesConfiguration::treeCapitator,
            lifecycleFactory = { TreeCapitatorModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "restrictions",
            enabledSelector = ModulesConfiguration::restrictions,
            lifecycleFactory = { RestrictionModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "ore_generation",
            enabledSelector = ModulesConfiguration::oreGeneration,
            lifecycleFactory = { OreGenerationModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "inventory_sort",
            enabledSelector = ModulesConfiguration::inventorySort,
            lifecycleFactory = { InventorySortModule(bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "jail",
            enabledSelector = ModulesConfiguration::jail,
            lifecycleFactory = { JailModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "invisible_item_frames",
            enabledSelector = ModulesConfiguration::invisibleItemFrames,
            lifecycleFactory = { InvisibleItemFrameModule(bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "gathering",
            enabledSelector = ModulesConfiguration::gathering,
            lifecycleFactory = { GatheringModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "street",
            enabledSelector = ModulesConfiguration::street,
            lifecycleFactory = { StreetModule(coreModule, bukkitCoreModule).lifecycle }
        ),
        ModuleEntry(
            name = "sethome",
            enabledSelector = ModulesConfiguration::sethome,
            lifecycleFactory = {
                SetHomeModule(
                    commandRegistrarContext = coreModule.commandRegistrarContext,
                    dataFolder = coreModule.dataFolder,
                    stringFormat = coreModule.jsonStringFormat,
                    coreModule = coreModule
                ).lifecycle
            }
        ),
        ModuleEntry(
            name = "pvp_guard",
            enabledSelector = ModulesConfiguration::pvpGuard,
            lifecycleFactory = {
                BukkitPvpGuardModule(
                    coreModule = coreModule,
                    bukkitCoreModule = bukkitCoreModule,
                    pvpGuardModule = pvpGuardModule
                ).lifecycle
            }
        ),
        ModuleEntry(
            name = "duel",
            enabledSelector = ModulesConfiguration::duel,
            lifecycleFactory = {
                DuelModule(
                    coreModule = coreModule,
                    bukkitCoreModule = bukkitCoreModule,
                    pvpGuardModule = pvpGuardModule
                ).lifecycle
            }
        )
    )

    val lifecycle: Lifecycle = ModulesLifecycle(
        reader = {
            coreModule.yamlFormat.readOrCreate(
                serializer = serializer<ModulesConfiguration>(),
                file = coreModule.dataFolder.resolve("modules.yml"),
                factory = ::ModulesConfiguration
            )
        },
        defaultConfiguration = ModulesConfiguration(),
        entries = entries
    )

    @Serializable
    data class ModulesConfiguration(
        @SerialName("menu")
        val menu: Boolean = false,
        @SerialName("broadcast")
        val broadcast: Boolean = false,
        @SerialName("sit")
        val sit: Boolean = false,
        @SerialName("claims")
        val claims: Boolean = false,
        @SerialName("money_drop")
        val moneyDrop: Boolean = false,
        @SerialName("playtime_reward")
        val playtimeReward: Boolean = false,
        @SerialName("auto_crop")
        val autoCrop: Boolean = false,
        @SerialName("newbee")
        val newbee: Boolean = false,
        @SerialName("antiswear")
        val antiswear: Boolean = false,
        @SerialName("money_advancements")
        val moneyAdvancements: Boolean = false,
        @SerialName("chat_game")
        val chatGame: Boolean = false,
        @SerialName("tree_capitator")
        val treeCapitator: Boolean = false,
        @SerialName("restrictions")
        val restrictions: Boolean = false,
        @SerialName("ore_generation")
        val oreGeneration: Boolean = false,
        @SerialName("inventory_sort")
        val inventorySort: Boolean = false,
        @SerialName("jail")
        val jail: Boolean = false,
        @SerialName("invisible_item_frames")
        val invisibleItemFrames: Boolean = false,
        @SerialName("gathering")
        val gathering: Boolean = false,
        @SerialName("sethome")
        val sethome: Boolean = false,
        @SerialName("pvp_guard")
        val pvpGuard: Boolean = false,
        @SerialName("duel")
        val duel: Boolean = false,
        @SerialName("street")
        val street: Boolean = false
    )
}
