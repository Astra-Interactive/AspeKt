package ru.astrainteractive.aspekt.module.newbee.krate

import kotlinx.serialization.StringFormat
import kotlinx.serialization.serializer
import ru.astrainteractive.aspekt.core.util.readOrDefault
import ru.astrainteractive.aspekt.module.newbee.model.NewBeeConfiguration
import ru.astrainteractive.aspekt.module.newbee.util.problems
import ru.astrainteractive.aspekt.module.newbee.util.withoutProblems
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
        val configuration = stringFormat.readOrDefault(
            serializer = serializer<NewBeeConfiguration>(),
            file = file,
            factory = ::NewBeeConfiguration
        )
        configuration.problems.forEach { problem -> logger.error { "#loader ${file.name}: $problem" } }
        configuration.withoutProblems()
    }
).asCachedKrate() {
    companion object {
        private val logger = JUtiltLogger("AspeKt-NewBeeConfigurationKrate")
    }
}
