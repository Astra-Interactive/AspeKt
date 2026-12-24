@file:Suppress("RootModuleConstruction")

package ru.astrainteractive.aspekt.di

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import ru.astrainteractive.aspekt.command.api.di.CommandsModule
import ru.astrainteractive.aspekt.command.bukkit.di.BukkitCommandsModule
import ru.astrainteractive.aspekt.core.di.BukkitCoreModule
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.feature.di.FeatureGate
import ru.astrainteractive.aspekt.feature.file.FileFeatureFlagReader
import ru.astrainteractive.aspekt.inventorysort.di.InventorySortModule
import ru.astrainteractive.aspekt.invisibleitemframes.di.InvisibleItemFrameModule
import ru.astrainteractive.aspekt.module.antiswear.di.AntiSwearModule
import ru.astrainteractive.aspekt.module.autocrop.di.AutoCropModule
import ru.astrainteractive.aspekt.module.broadcast.di.AutoBroadcastModule
import ru.astrainteractive.aspekt.module.chatgame.di.ChatGameModule
import ru.astrainteractive.aspekt.module.claims.api.di.ClaimModule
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
import ru.astrainteractive.aspekt.module.treecapitator.di.TreeCapitatorModule
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.brigadier.command.PaperMultiplatformCommands
import ru.astrainteractive.astralibs.command.api.registrar.PaperCommandRegistrarContext
import ru.astrainteractive.astralibs.coroutines.DefaultBukkitDispatchers
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.lifecycle.LifecyclePlugin
import ru.astrainteractive.astralibs.server.bridge.BukkitPlatformServer

internal class RootModule(plugin: LifecyclePlugin) {
    private val coreModule: CoreModule = CoreModule(
        dataFolder = plugin.dataFolder,
        dispatchers = DefaultBukkitDispatchers(plugin),
        platformServer = BukkitPlatformServer(),
        multiplatformCommand = MultiplatformCommand(PaperMultiplatformCommands()),
        commandRegistrarContextFactory = { coroutineScope -> PaperCommandRegistrarContext(coroutineScope, plugin) }
    )
    private val bukkitCoreModule: BukkitCoreModule = BukkitCoreModule(
        plugin = plugin,
        mainScope = coreModule.mainScope
    )

    private val menuModuleGate = FeatureGate(
        featureClass = MenuModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = MenuModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { MenuModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = MenuModule::lifecycle
    )
    private val autoBroadcastModuleGate = FeatureGate(
        featureClass = AutoBroadcastModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = AutoBroadcastModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { AutoBroadcastModule(coreModule) },
        lifecycleSelector = AutoBroadcastModule::lifecycle
    )
    private val sitModuleGate = FeatureGate(
        featureClass = SitModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = SitModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { SitModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = SitModule::lifecycle
    )
    private val claimModuleGate = FeatureGate(
        featureClass = BukkitClaimModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = ClaimModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = {
            BukkitClaimModule(
                coreModule = coreModule,
                bukkitCoreModule = bukkitCoreModule
            )
        },
        lifecycleSelector = BukkitClaimModule::lifecycle
    )
    private val moneyDropModuleGate = FeatureGate(
        featureClass = MoneyDropModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = MoneyDropModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { MoneyDropModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = MoneyDropModule::lifecycle
    )
    private val playtimeRewardModuleGate = FeatureGate(
        featureClass = PlaytimeRewardModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = PlaytimeRewardModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { PlaytimeRewardModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = PlaytimeRewardModule::lifecycle
    )
    private val autoCropModuleGate = FeatureGate(
        featureClass = AutoCropModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = AutoCropModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { AutoCropModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = AutoCropModule::lifecycle
    )
    private val newBeeModuleGate = FeatureGate(
        featureClass = NewBeeModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = NewBeeModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { NewBeeModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = NewBeeModule::lifecycle
    )
    private val antiSwearModuleGate = FeatureGate(
        featureClass = AntiSwearModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = AntiSwearModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { AntiSwearModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = AntiSwearModule::lifecycle
    )
    private val moneyAdvancementModuleGate = FeatureGate(
        featureClass = MoneyAdvancementModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = MoneyAdvancementModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { MoneyAdvancementModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = MoneyAdvancementModule::lifecycle
    )
    private val chatGameModuleGate = FeatureGate(
        featureClass = ChatGameModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = ChatGameModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { ChatGameModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = ChatGameModule::lifecycle
    )
    private val restrictionModuleGate = FeatureGate(
        featureClass = RestrictionModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = RestrictionModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { RestrictionModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = RestrictionModule::lifecycle
    )
    private val oreGenerationModuleGate = FeatureGate(
        featureClass = OreGenerationModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = OreGenerationModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { OreGenerationModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = OreGenerationModule::lifecycle
    )
    private val treeCapitatorModuleGate = FeatureGate(
        featureClass = TreeCapitatorModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = TreeCapitatorModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { TreeCapitatorModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = TreeCapitatorModule::lifecycle
    )
    private val inventorySortModuleGate = FeatureGate(
        featureClass = InventorySortModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = InventorySortModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { InventorySortModule(bukkitCoreModule) },
        lifecycleSelector = InventorySortModule::lifecycle
    )
    private val jailModuleGate = FeatureGate(
        featureClass = JailModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = JailModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { JailModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = JailModule::lifecycle
    )
    private val invisibleItemFrameModuleGate = FeatureGate(
        featureClass = InvisibleItemFrameModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = InvisibleItemFrameModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { InvisibleItemFrameModule(bukkitCoreModule) },
        lifecycleSelector = InvisibleItemFrameModule::lifecycle
    )
    private val gatheringModuleGate = FeatureGate(
        featureClass = GatheringModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = GatheringModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = { GatheringModule(coreModule, bukkitCoreModule) },
        lifecycleSelector = GatheringModule::lifecycle
    )
    private val setHomeModuleGate = FeatureGate(
        featureClass = SetHomeModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = SetHomeModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = {
            SetHomeModule(
                commandRegistrarContext = coreModule.commandRegistrarContext,
                dataFolder = coreModule.dataFolder,
                stringFormat = coreModule.jsonStringFormat,
                coreModule = coreModule
            )
        },
        lifecycleSelector = SetHomeModule::lifecycle
    )
    private val pvpGuardModule = PvpGuardModule()
    private val pvpGuardModuleGate = FeatureGate(
        featureClass = BukkitPvpGuardModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = BukkitPvpGuardModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = {
            BukkitPvpGuardModule(
                coreModule = coreModule,
                bukkitCoreModule = bukkitCoreModule,
                pvpGuardModule = pvpGuardModule
            )
        },
        lifecycleSelector = BukkitPvpGuardModule::lifecycle
    )
    private val duelModuleGate = FeatureGate(
        featureClass = DuelModule::class,
        flagReader = FileFeatureFlagReader(
            yamlFormat = coreModule.yamlFormat,
            file = DuelModule.resolveConfigurationFile(coreModule.dataFolder)
        ),
        featureFactory = {
            DuelModule(
                coreModule = coreModule,
                bukkitCoreModule = bukkitCoreModule,
                pvpGuardModule = pvpGuardModule
            )
        },
        lifecycleSelector = DuelModule::lifecycle
    )

    private val bukkitCommandsModule by lazy {
        BukkitCommandsModule(
            bukkitCoreModule = bukkitCoreModule,
            coreModule = coreModule
        )
    }
    private val commandModule by lazy {
        CommandsModule(
            coreModule = coreModule,
            lifecyclePlugin = plugin
        )
    }

    private val lifecycles: List<Lifecycle>
        get() = listOf(
            coreModule.lifecycle,
            bukkitCoreModule.lifecycle,
            bukkitCommandsModule.lifecycle,
            commandModule.lifecycle,
            menuModuleGate,
            autoBroadcastModuleGate,
            sitModuleGate,
            claimModuleGate,
            moneyDropModuleGate,
            playtimeRewardModuleGate,
            autoCropModuleGate,
            newBeeModuleGate,
            antiSwearModuleGate,
            moneyAdvancementModuleGate,
            chatGameModuleGate,
            treeCapitatorModuleGate,
            restrictionModuleGate,
            oreGenerationModuleGate,
            inventorySortModuleGate,
            jailModuleGate,
            invisibleItemFrameModuleGate,
            gatheringModuleGate,
            setHomeModuleGate,
            pvpGuardModuleGate,
            duelModuleGate
        )

    val lifecycle = Lifecycle.Lambda(
        onEnable = {
            lifecycles.forEach(Lifecycle::onEnable)
        },
        onReload = {
            lifecycles.forEach(Lifecycle::onReload)
            Bukkit.getOnlinePlayers().forEach(Player::closeInventory)
        },
        onDisable = {
            lifecycles.reversed().forEach(Lifecycle::onDisable)
            HandlerList.unregisterAll(bukkitCoreModule.plugin)
            Bukkit.getOnlinePlayers().forEach(Player::closeInventory)
        }
    )
}
