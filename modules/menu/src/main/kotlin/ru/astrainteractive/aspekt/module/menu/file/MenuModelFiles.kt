package ru.astrainteractive.aspekt.module.menu.file

import kotlinx.serialization.StringFormat
import ru.astrainteractive.aspekt.module.menu.model.MenuConfiguration
import ru.astrainteractive.aspekt.module.menu.util.withoutBrokenItems
import ru.astrainteractive.astralibs.util.parse
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File

internal fun readMenuModels(
    dataFolder: File,
    yamlFormat: StringFormat,
    logger: Logger
): List<MenuConfiguration> {
    val menuFolder = File(dataFolder, "menu")
    if (!menuFolder.exists()) menuFolder.mkdirs()
    return menuFolder.listFiles()
        .orEmpty()
        .filter(File::exists)
        .filter(File::isFile)
        .sortedBy(File::getName)
        .mapNotNull { file ->
            yamlFormat.parse<MenuConfiguration>(file)
                .onFailure { t -> logger.error(t) { "The menu ${file.name} is skipped: it can't be read" } }
                .getOrNull()
                ?.withoutBrokenItems(file = file, logger = logger)
        }
}
