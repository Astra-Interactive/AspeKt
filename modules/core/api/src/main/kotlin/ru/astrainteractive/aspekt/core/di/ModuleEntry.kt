package ru.astrainteractive.aspekt.core.di

import ru.astrainteractive.astralibs.lifecycle.Lifecycle

class ModuleEntry<T : Any>(
    val name: String,
    val enabledSelector: EnabledSelector<T>,
    val lifecycleFactory: LifecycleFactory
) {
    fun interface EnabledSelector<T : Any> {
        operator fun invoke(configuration: T): Boolean
    }

    fun interface LifecycleFactory {
        operator fun invoke(): Lifecycle
    }
}
