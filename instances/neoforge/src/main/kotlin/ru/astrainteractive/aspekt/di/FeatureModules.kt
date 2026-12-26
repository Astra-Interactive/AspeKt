package ru.astrainteractive.aspekt.di

import com.charleskorn.kaml.PolymorphismStyle
import com.charleskorn.kaml.Yaml
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer
import ru.astrainteractive.aspekt.core.di.CoreModule
import ru.astrainteractive.aspekt.core.di.ModuleEntry
import ru.astrainteractive.aspekt.core.di.ModulesLifecycle
import ru.astrainteractive.aspekt.core.util.readOrCreate
import ru.astrainteractive.aspekt.module.auth.api.di.AuthApiModule
import ru.astrainteractive.aspekt.module.auth.exposed.di.AuthExposedModule
import ru.astrainteractive.aspekt.module.auth.neoforge.di.ForgeAuthModule
import ru.astrainteractive.aspekt.module.claims.neoforge.di.NeoForgeClaimModule
import ru.astrainteractive.aspekt.module.rtp.api.di.RtpModule
import ru.astrainteractive.aspekt.module.rtp.minecraft.search.MinecraftSafeLocationProvider
import ru.astrainteractive.aspekt.module.sethome.api.di.SetHomeModule
import ru.astrainteractive.aspekt.module.tpa.api.di.TpaModule
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.util.YamlStringFormat
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File

internal class FeatureModules(
    private val coreModule: CoreModule
) : Logger by JUtiltLogger("AspeKt-FeatureModules") {
    private val entries: List<ModuleEntry<ModulesConfiguration>> = listOf(
        ModuleEntry(
            name = "auth",
            enabledSelector = { configuration -> configuration.auth?.neoforge == true },
            lifecycleFactory = ::buildAuthLifecycle
        ),
        ModuleEntry(
            name = "claims",
            enabledSelector = ModulesConfiguration::claims,
            lifecycleFactory = {
                NeoForgeClaimModule(
                    commandRegistrarContext = coreModule.commandRegistrarContext,
                    coreModule = coreModule
                ).lifecycle
            }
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
            name = "tpa",
            enabledSelector = ModulesConfiguration::tpa,
            lifecycleFactory = {
                TpaModule(
                    coreModule = coreModule,
                    commandRegistrarContext = coreModule.commandRegistrarContext
                ).lifecycle
            }
        ),
        ModuleEntry(
            name = "rtp",
            enabledSelector = ModulesConfiguration::rtp,
            lifecycleFactory = {
                RtpModule(
                    coreModule = coreModule,
                    commandRegistrarContext = coreModule.commandRegistrarContext,
                    multiplatformCommand = coreModule.multiplatformCommand,
                    safeLocationProviderFactory = { rtpConfigKrate ->
                        MinecraftSafeLocationProvider(
                            rtpConfigKrate = rtpConfigKrate,
                            dispatchers = coreModule.dispatchers
                        )
                    }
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

    private fun buildAuthLifecycle(): Lifecycle {
        val dataFolder = coreModule.dataFolder.resolve("auth").also(File::mkdirs)
        val stringFormat = YamlStringFormat(
            configuration = Yaml.default.configuration.copy(
                encodeDefaults = true,
                strictMode = false,
                polymorphismStyle = PolymorphismStyle.Property
            )
        )
        val authExposedModule = AuthExposedModule(ioScope = coreModule.ioScope, dataFolder = dataFolder)
        val authApiModule = AuthApiModule(
            authRepository = authExposedModule.authRepository,
            ioScope = coreModule.ioScope,
            dataFolder = dataFolder,
            stringFormat = stringFormat
        )
        val forgeAuthModule = ForgeAuthModule(
            authApiModule = authApiModule,
            coreModule = coreModule,
            commandRegistrarContext = coreModule.commandRegistrarContext
        )
        val lifecycles = listOf(
            authExposedModule.lifecycle,
            authApiModule.lifecycle,
            forgeAuthModule.lifecycle
        )
        return Lifecycle.Lambda(
            onEnable = { lifecycles.forEach(Lifecycle::onEnable) },
            onReload = { lifecycles.forEach(Lifecycle::onReload) },
            onDisable = {
                lifecycles.reversed().forEach { lifecycle ->
                    runCatching(lifecycle::onDisable)
                        .onFailure { t -> error(t) { "A part of the auth module was not disabled completely" } }
                }
            }
        )
    }

    @Serializable
    data class ModulesConfiguration(
        @SerialName("auth")
        val auth: Auth? = Auth(),
        @SerialName("claims")
        val claims: Boolean = false,
        @SerialName("sethome")
        val sethome: Boolean = false,
        @SerialName("tpa")
        val tpa: Boolean = false,
        @SerialName("rtp")
        val rtp: Boolean = false
    ) {
        @Serializable
        data class Auth(
            @SerialName("neoforge")
            val neoforge: Boolean = false
        )
    }
}
