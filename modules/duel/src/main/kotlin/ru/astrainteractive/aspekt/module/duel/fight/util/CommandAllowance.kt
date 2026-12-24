package ru.astrainteractive.aspekt.module.duel.fight.util

private fun String.toCommandWords(): List<String> {
    return trim()
        .removePrefix("/")
        .lowercase()
        .split(" ")
        .filter(String::isNotEmpty)
}

internal fun isCommandAllowed(message: String, allowed: List<String>): Boolean {
    val leaveCommand = "duel leave"
    val words = message.toCommandWords()
    return allowed.plus(leaveCommand)
        .map(String::toCommandWords)
        .any { allowedWords -> words.take(allowedWords.size) == allowedWords }
}
