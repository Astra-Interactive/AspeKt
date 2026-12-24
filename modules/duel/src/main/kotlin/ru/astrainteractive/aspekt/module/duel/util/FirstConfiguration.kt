package ru.astrainteractive.aspekt.module.duel.util

internal fun isFirstConfiguration(text: String): Boolean {
    val featureFlagPrefix = "is_enabled:"
    return text.lines()
        .filter(String::isNotBlank)
        .all { line -> line.startsWith(featureFlagPrefix) && '#' !in line }
}
