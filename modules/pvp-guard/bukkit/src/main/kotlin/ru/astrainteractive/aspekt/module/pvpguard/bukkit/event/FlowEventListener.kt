package ru.astrainteractive.aspekt.module.pvpguard.bukkit.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.plugin.Plugin
import ru.astrainteractive.astralibs.event.flowEvent
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.reflect.KClass

internal abstract class FlowEventListener(
    mainScope: CoroutineScope,
    private val plugin: Plugin
) : Logger by JUtiltLogger("AspeKt-PvpGuard") {
    private val listenerScope = mainScope.coroutineContext.job
        .let(::SupervisorJob)
        .let(mainScope.coroutineContext::plus)
        .let(::CoroutineScope)

    protected abstract fun subscribe()

    protected fun <T : Event> launchHandler(
        eventClass: KClass<T>,
        eventPriority: EventPriority,
        ignoreCancelled: Boolean,
        handle: (T) -> Unit
    ) {
        val handledEvents = flowEvent(
            plugin = plugin,
            clazz = eventClass.java,
            eventPriority = eventPriority,
            ignoreCancelled = ignoreCancelled,
            includeSubclasses = true
        )
            .filterIsInstance(eventClass)
            .onEach { event ->
                runCatching { handle.invoke(event) }
                    .onFailure { t -> error(t) { "Players may be unprotected: ${event.eventName} is not handled" } }
            }
        listenerScope.launch(start = CoroutineStart.UNDISPATCHED) { handledEvents.collect() }
    }

    fun onEnable() {
        listenerScope.coroutineContext.cancelChildren()
        subscribe()
    }

    fun onDisable() {
        listenerScope.cancel()
    }
}
