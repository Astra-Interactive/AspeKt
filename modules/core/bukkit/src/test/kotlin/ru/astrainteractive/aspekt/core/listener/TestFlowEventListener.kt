package ru.astrainteractive.aspekt.core.listener

import kotlinx.coroutines.CoroutineScope
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.plugin.Plugin
import kotlin.reflect.KClass

internal class TestFlowEventListener(
    mainScope: CoroutineScope,
    plugin: Plugin,
    private val subscriptions: TestFlowEventListener.() -> Unit
) : FlowEventListener(
    mainScope = mainScope,
    plugin = plugin,
    loggerName = "AspeKt-TestFlowEventListener"
) {

    override fun subscribe() {
        subscriptions.invoke(this)
    }

    fun <T : Event> listen(
        eventClass: KClass<T>,
        eventPriority: EventPriority,
        ignoreCancelled: Boolean,
        handle: (T) -> Unit
    ) {
        launchHandler(
            eventClass = eventClass,
            eventPriority = eventPriority,
            ignoreCancelled = ignoreCancelled,
            handle = handle
        )
    }
}
