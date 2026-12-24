package ru.astrainteractive.aspekt.module.duel.util

private const val FEATURE_FLAG_PREFIX = "is_enabled:"

internal fun isFirstConfiguration(text: String): Boolean {
    return text.lines()
        .filter(String::isNotBlank)
        .all { line -> line.startsWith(FEATURE_FLAG_PREFIX) && '#' !in line }
}
