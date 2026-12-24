package ru.astrainteractive.aspekt.feature.di

import ru.astrainteractive.aspekt.feature.fake.FakeFeature
import ru.astrainteractive.aspekt.feature.fake.FakeFeatureFlagReader
import ru.astrainteractive.aspekt.feature.model.ModuleState
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotSame

class FeatureGateReloadFailureTest {

    private fun buildFailingReloadLifecycle(feature: FakeFeature): Lifecycle {
        return Lifecycle.Lambda(
            onEnable = { feature.lifecycle.onEnable() },
            onDisable = { feature.lifecycle.onDisable() },
            onReload = { error("Reload failed") }
        )
    }

    private fun createGate(flagReader: FakeFeatureFlagReader): FeatureGate<FakeFeature> {
        return FeatureGate(
            featureClass = FakeFeature::class,
            flagReader = flagReader,
            featureFactory = { FakeFeature("feature", mutableListOf()) },
            lifecycleSelector = ::buildFailingReloadLifecycle
        )
    }

    private fun requireEnabledFeature(gate: FeatureGate<FakeFeature>): FakeFeature {
        val state = gate.currentState
        assertIs<ModuleState.Enabled<FakeFeature>>(state)
        return state.feature
    }

    @Test
    fun GIVEN_enabled_gate_WHEN_reload_throws_THEN_gate_disabled_without_exception() {
        val gate = createGate(flagReader = FakeFeatureFlagReader(isEnabled = true))
        gate.onEnable()
        val feature = requireEnabledFeature(gate)

        gate.onReload()

        assertEquals(ModuleState.Disabled, gate.currentState)
        assertEquals(1, feature.disableCount)
    }

    @Test
    fun GIVEN_gate_disabled_by_reload_failure_WHEN_reload_with_flag_on_THEN_new_feature_enabled() {
        val gate = createGate(flagReader = FakeFeatureFlagReader(isEnabled = true))
        gate.onEnable()
        val failedFeature = requireEnabledFeature(gate)
        gate.onReload()

        gate.onReload()

        val recreatedFeature = requireEnabledFeature(gate)
        assertNotSame(failedFeature, recreatedFeature)
    }
}
