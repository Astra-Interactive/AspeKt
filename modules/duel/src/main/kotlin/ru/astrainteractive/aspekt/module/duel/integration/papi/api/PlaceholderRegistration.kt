package ru.astrainteractive.aspekt.module.duel.integration.papi.api

internal interface PlaceholderRegistration {
    fun isRegistered(): Boolean

    fun register(): Boolean

    fun unregister(): Boolean
}
