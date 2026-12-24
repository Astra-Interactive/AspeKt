package ru.astrainteractive.aspekt.module.newbee.krate

import kotlinx.serialization.StringFormat
import ru.astrainteractive.aspekt.module.newbee.model.NewBeeConfiguration
import ru.astrainteractive.aspekt.module.newbee.util.problems
import ru.astrainteractive.aspekt.module.newbee.util.withoutProblems
import ru.astrainteractive.astralibs.util.parse
import ru.astrainteractive.astralibs.util.writeIntoFile
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.asCachedKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import java.io.File

internal class NewBeeConfigurationKrate(
    file: File,
    stringFormat: StringFormat
) : CachedKrate<NewBeeConfiguration> by DefaultMutableKrate(
    factory = ::NewBeeConfiguration,
    loader = {
        if (file.length() == 0L) stringFormat.writeIntoFile(NewBeeConfiguration(), file)
        stringFormat.parse<NewBeeConfiguration>(file)
            .onSuccess { configuration ->
                stringFormat.writeIntoFile(configuration, file)
                configuration.problems.forEach { problem -> logger.error { "#loader ${file.name}: $problem" } }
            }
            .onFailure { t ->
                logger.error {
                    "#loader ${file.name} cannot be read, new players get nothing until it is fixed: ${t.message}"
                }
                stringFormat.writeIntoFile(
                    value = NewBeeConfiguration(),
                    file = file.resolveSibling("${file.nameWithoutExtension}.default.${file.extension}")
                )
            }
            .map(NewBeeConfiguration::withoutProblems)
            .getOrElse { _ ->
                NewBeeConfiguration(
                    permissions = emptyList(),
                    isJoinMessageEnabled = false
                )
            }
    }
).asCachedKrate() {
    companion object {
        private val logger = JUtiltLogger("AspeKt-NewBeeConfigurationKrate")
    }
}
