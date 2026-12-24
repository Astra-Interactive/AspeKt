package ru.astrainteractive.aspekt.module.duel.fight.util

private const val LEAVE_COMMAND = "duel leave"

private fun String.toCommandWords(): List<String> {
    return trim()
        .removePrefix("/")
        .lowercase()
        .split(" ")
        .filter(String::isNotEmpty)
}

internal fun isCommandAllowed(message: String, allowed: List<String>): Boolean {
    val words = message.toCommandWords()
    return allowed.plus(LEAVE_COMMAND)
        .map(String::toCommandWords)
        .any { allowedWords -> words.take(allowedWords.size) == allowedWords }
}
