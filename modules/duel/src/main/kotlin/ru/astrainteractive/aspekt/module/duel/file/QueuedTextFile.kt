package ru.astrainteractive.aspekt.module.duel.file

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class QueuedTextFile(
    private val atomicTextFile: AtomicTextFile,
    private val ioScope: CoroutineScope,
    private val shouldKeepFailedText: Boolean = false
) : Logger by JUtiltLogger("AspeKt-QueuedTextFile") {
    private val pendingTextState = MutableStateFlow<String?>(null)
    private val writeMutex = Mutex()

    private suspend fun writePending() {
        writeMutex.withLock {
            val text = pendingTextState.value ?: return
            val isWritten = atomicTextFile.write(text)
                .onFailure { t -> error(t) { "Could not write ${atomicTextFile.name}" } }
                .isSuccess
            if (!isWritten && shouldKeepFailedText) return
            pendingTextState.update { pendingText -> pendingText.takeIf { pendingText != text } }
        }
    }

    fun find(): Result<String?> {
        val pendingText = pendingTextState.value ?: return atomicTextFile.find()
        return Result.success(pendingText)
    }

    fun write(text: String) {
        pendingTextState.value = text
        ioScope.launch { writePending() }
    }

    suspend fun writeNow(text: String): Result<Unit> {
        return writeMutex.withLock {
            atomicTextFile.write(text).onSuccess { pendingTextState.value = null }
        }
    }

    fun retryWrite() {
        if (pendingTextState.value != null) ioScope.launch { writePending() }
    }

    fun awaitWrites() {
        runBlocking { writePending() }
    }
}
