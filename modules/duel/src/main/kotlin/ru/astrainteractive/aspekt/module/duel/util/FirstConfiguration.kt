package ru.astrainteractive.aspekt.module.duel.util

internal fun isFirstConfiguration(text: String): Boolean {
    val oldFlagPrefix = "is_enabled:"
    return text.lines()
        .filter(String::isNotBlank)
        .all { line -> line.startsWith(oldFlagPrefix) && '#' !in line }
}
