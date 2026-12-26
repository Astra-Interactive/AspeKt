package ru.astrainteractive.aspekt.core.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import ru.astrainteractive.klibs.mikro.core.logging.Logger

fun <T : Any> Flow<T>.onEachCatching(logger: Logger, handle: (T) -> Unit): Flow<T> {
    return onEach { event ->
        runCatching { handle.invoke(event) }.onFailure { t ->
            logger.error(t) { "${event.javaClass.name} is not handled, the listener keeps working" }
        }
    }
}
