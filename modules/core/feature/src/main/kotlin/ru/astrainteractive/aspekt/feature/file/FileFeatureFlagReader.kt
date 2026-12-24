@file:Suppress("ImplementationVisibility")

package ru.astrainteractive.aspekt.feature.file

import kotlinx.serialization.StringFormat
import ru.astrainteractive.aspekt.feature.api.FeatureFlagReader
import ru.astrainteractive.aspekt.feature.model.FeatureFlag
import ru.astrainteractive.astralibs.util.parse
import ru.astrainteractive.astralibs.util.writeIntoFile
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File

class FileFeatureFlagReader(
    private val yamlFormat: StringFormat,
    private val file: File,
) : FeatureFlagReader,
    Logger by JUtiltLogger("AspeKt-FileFeatureFlagReader") {
    override fun read(): FeatureFlag {
        if (!file.exists()) {
            yamlFormat.writeIntoFile(FeatureFlag.DISABLED, file)
            return FeatureFlag.DISABLED
        }
        return yamlFormat.parse<FeatureFlag>(file)
            .onFailure { t ->
                error(t) { "Could not parse ${file.name}, its feature is disabled" }
            }
            .getOrDefault(FeatureFlag.DISABLED)
    }
}
