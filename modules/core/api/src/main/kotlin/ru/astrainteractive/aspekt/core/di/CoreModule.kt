package ru.astrainteractive.aspekt.core.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.StringFormat
import kotlinx.serialization.json.Json
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.util.krateOf
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.exception.CommandExceptionHandler
import ru.astrainteractive.astralibs.command.api.exception.DefaultCommandExceptionHandler
import ru.astrainteractive.astralibs.command.api.registrar.CommandRegistrarContext
import ru.astrainteractive.astralibs.coroutines.CoroutineScopes
import ru.astrainteractive.astralibs.coroutines.DefaultCoroutineScopes
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.localization.markup.AutoComponentSerializer
import ru.astrainteractive.astralibs.localization.markup.KyoriComponentSerializer
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astralibs.util.YamlStringFormat
import ru.astrainteractive.klibs.kstorage.api.asCachedKrate
import ru.astrainteractive.klibs.kstorage.api.asCachedMutableKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import java.io.File

class CoreModule(
    val dataFolder: File,
    val dispatchers: KotlinDispatchers,
    val platformServer: PlatformServer,
    multiplatformCommand: MultiplatformCommand,
    commandRegistrarContextFactory: CommandRegistrarContextFactory
) {
    fun interface CommandRegistrarContextFactory {
        operator fun invoke(mainScope: CoroutineScope): CommandRegistrarContext
    }

    val coroutineScopes: CoroutineScopes = DefaultCoroutineScopes(
        dispatchers = dispatchers,
        logger = JUtiltLogger("CoroutineExceptionHandler-AspeKt")
    )

    val ioScope: CoroutineScope
        get() = coroutineScopes.ioScope

    val mainScope: CoroutineScope
        get() = coroutineScopes.mainScope

    val unconfinedScope: CoroutineScope
        get() = coroutineScopes.unconfinedScope

    val commandRegistrarContext = commandRegistrarContextFactory.invoke(unconfinedScope)

    val yamlFormat: StringFormat = YamlStringFormat.withPropertyPolymorphism()

    val translationKrate = yamlFormat
        .krateOf(file = dataFolder.resolve("translations.yml"), factory = ::PluginTranslation)
        .asCachedMutableKrate()

    val commandExceptionHandler: CommandExceptionHandler = DefaultCommandExceptionHandler(
        multiplatformCommand = multiplatformCommand,
        messagesProvider = { translationKrate.cachedValue.commandError },
        logger = JUtiltLogger("AspeKt-CommandExceptionHandler")
    )

    val multiplatformCommand: MultiplatformCommand = multiplatformCommand.withFailureHandler(
        commandExceptionHandler::onFailure
    )

    val kyoriKrate = DefaultMutableKrate<KyoriComponentSerializer>(
        loader = { null },
        factory = { AutoComponentSerializer }
    ).asCachedKrate()

    val jsonStringFormat: StringFormat = Json {
        isLenient = true
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    @Suppress("TrivialLambdaReference")
    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {},
        onReload = {
            translationKrate.getValue()
        },
        onDisable = {
            coroutineScopes.onDisable()
        }
    )
}
