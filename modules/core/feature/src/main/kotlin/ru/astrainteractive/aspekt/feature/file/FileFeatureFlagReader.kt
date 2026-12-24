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
    private fun writeDefault() {
        runCatching { yamlFormat.writeIntoFile(FeatureFlag.DISABLED, file) }
            .onFailure { t -> error(t) { "#read could not write the default ${file.path}, its feature is disabled" } }
    }

    override fun read(): FeatureFlag {
        if (!file.exists()) {
            writeDefault()
            return FeatureFlag.DISABLED
        }
        if (file.length() == 0L) return FeatureFlag.DISABLED
        return yamlFormat.parse<FeatureFlag>(file)
            .onFailure { t -> error(t) { "#read could not read ${file.path}, its feature is disabled" } }
            .getOrDefault(FeatureFlag.DISABLED)
    }
}
