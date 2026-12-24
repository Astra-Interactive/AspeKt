package ru.astrainteractive.aspekt.module.menu.util

import ru.astrainteractive.aspekt.module.menu.model.MenuConfiguration
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File

internal fun MenuConfiguration.withoutBrokenItems(file: File, logger: Logger): MenuConfiguration {
    val shownItems = items.filter { (itemKey, menuItem) ->
        val problem = menuItem.findProblem(menuSize = size)
        if (problem != null) {
            logger.error { "The item '$itemKey' of the menu ${file.name} is not shown: $problem" }
        }
        problem == null
    }
    return copy(items = shownItems)
}
