package ru.astrainteractive.aspekt.core.di

import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

class ModulesLifecycle<T : Any>(
    private val reader: ConfigurationReader<T>,
    private val defaultConfiguration: T,
    private val entries: List<ModuleEntry<T>>
) : Lifecycle,
    Logger by JUtiltLogger("AspeKt-ModulesLifecycle") {

    fun interface ConfigurationReader<T : Any> {
        operator fun invoke(): T?
    }

    private val runningModules = linkedMapOf<String, Lifecycle>()

    private fun disable(name: String) {
        val lifecycle = runningModules.remove(name) ?: return
        runCatching(lifecycle::onDisable)
            .onFailure { t -> error(t) { "Could not disable module '$name' completely" } }
    }

    private fun enable(entry: ModuleEntry<T>) {
        val name = entry.name
        val lifecycle = runCatching(entry.lifecycleFactory::invoke)
            .onFailure { t -> error(t) { "Could not create module '$name', it stays off until the next reload" } }
            .getOrNull()
            ?: return
        runningModules[name] = lifecycle
        runCatching(lifecycle::onEnable).onFailure { t ->
            error(t) { "Could not enable module '$name', it stays off until the next reload" }
            disable(name)
        }
    }

    private fun reload(name: String, lifecycle: Lifecycle) {
        runCatching(lifecycle::onReload).onFailure { t ->
            error(t) { "Could not reload module '$name', it stays off until the next reload" }
            disable(name)
        }
    }

    private fun apply(configuration: T) {
        entries.forEach { entry ->
            val isEnabled = entry.enabledSelector.invoke(configuration)
            val lifecycle = runningModules[entry.name]
            when {
                isEnabled && lifecycle != null -> reload(entry.name, lifecycle)
                isEnabled -> enable(entry)
                else -> disable(entry.name)
            }
        }
    }

    private fun logRunningModules() {
        val names = entries.map(ModuleEntry<T>::name).filter(runningModules::containsKey)
        info { "Running modules: $names" }
    }

    override fun onEnable() {
        val configuration = reader.invoke()
        if (configuration == null) {
            error { "The list of modules can't be read, every module is off until it is fixed" }
        }
        apply(configuration ?: defaultConfiguration)
        logRunningModules()
    }

    override fun onReload() {
        val configuration = reader.invoke()
        if (configuration == null) {
            error { "The list of modules can't be read, the running modules stay as they are" }
            entries.forEach { entry ->
                runningModules[entry.name]?.let { lifecycle -> reload(entry.name, lifecycle) }
            }
        } else {
            apply(configuration)
        }
        logRunningModules()
    }

    override fun onDisable() {
        entries.asReversed().forEach { entry -> disable(entry.name) }
    }
}
