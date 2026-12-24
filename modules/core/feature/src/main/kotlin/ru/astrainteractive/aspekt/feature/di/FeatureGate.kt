package ru.astrainteractive.aspekt.feature.di

import ru.astrainteractive.aspekt.feature.api.FeatureFlagReader
import ru.astrainteractive.aspekt.feature.model.ModuleState
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.reflect.KClass

class FeatureGate<T : Any>(
    featureClass: KClass<T>,
    private val flagReader: FeatureFlagReader,
    private val featureFactory: Factory<T>,
    private val lifecycleSelector: LifecycleSelector<T>,
) : Lifecycle,
    Logger by JUtiltLogger("AspeKt-FeatureGate-${featureClass.java.simpleName}") {

    fun interface Factory<T : Any> {
        operator fun invoke(): T?
    }

    fun interface LifecycleSelector<T : Any> {
        operator fun invoke(feature: T): Lifecycle
    }

    internal val name: String = featureClass.java.simpleName

    private var state: ModuleState<T> = ModuleState.Disabled

    val currentState: ModuleState<T>
        get() = state

    private fun enableNow() {
        runCatching {
            featureFactory.invoke()?.also { feature -> lifecycleSelector.invoke(feature).onEnable() }
        }.onSuccess { feature ->
            if (feature == null) {
                warn { "Feature '$name' stays disabled: it cannot be created now" }
                return
            }
            state = ModuleState.Enabled(feature)
            info { "Feature '$name' enabled" }
        }.onFailure { t ->
            error(t) { "Could not enable feature '$name'" }
        }
    }

    private fun disableNow() {
        val current = state as? ModuleState.Enabled<T> ?: return
        state = ModuleState.Disabled
        runCatching { lifecycleSelector.invoke(current.feature).onDisable() }
            .onFailure { t -> error(t) { "Error while disabling feature '$name'" } }
        info { "Feature '$name' disabled" }
    }

    private fun sync() {
        val shouldBeEnabled = flagReader.read().isEnabled
        val current = state
        when {
            shouldBeEnabled && current is ModuleState.Disabled -> enableNow()
            !shouldBeEnabled && current is ModuleState.Enabled -> disableNow()
        }
    }

    override fun onEnable() {
        sync()
    }

    override fun onReload() {
        val wasEnabled = state is ModuleState.Enabled
        sync()
        val current = state
        if (wasEnabled && current is ModuleState.Enabled) {
            runCatching { lifecycleSelector.invoke(current.feature).onReload() }
                .onFailure { t ->
                    error(t) { "Could not reload feature '$name', it stays disabled until the next reload" }
                    disableNow()
                }
        }
    }

    override fun onDisable() {
        disableNow()
    }

    fun <R : Any> deriveEnabled(
        featureClass: KClass<R>,
        flagReader: FeatureFlagReader,
        lifecycleSelector: LifecycleSelector<R>,
        transform: (T) -> R,
    ): FeatureGate<R> {
        val parentFeatureGate = this
        return FeatureGate(
            featureClass = featureClass,
            flagReader = ParentGatedFeatureFlagReader(
                featureClass = featureClass,
                parentFeatureGate = parentFeatureGate,
                delegate = flagReader
            ),
            featureFactory = {
                when (val parentState = parentFeatureGate.currentState) {
                    is ModuleState.Enabled -> transform.invoke(parentState.feature)
                    ModuleState.Disabled -> null
                }
            },
            lifecycleSelector = lifecycleSelector
        )
    }
}
