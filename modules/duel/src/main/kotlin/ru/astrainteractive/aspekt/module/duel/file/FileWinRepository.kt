package ru.astrainteractive.aspekt.module.duel.file

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.serialization.StringFormat
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import ru.astrainteractive.aspekt.module.duel.api.WinRepository
import ru.astrainteractive.aspekt.module.duel.model.WinTable
import ru.astrainteractive.aspekt.module.duel.util.countWins
import ru.astrainteractive.aspekt.module.duel.util.findProblems
import ru.astrainteractive.aspekt.module.duel.util.withWin
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class FileWinRepository(
    private val queuedTextFile: QueuedTextFile,
    private val stringFormat: StringFormat
) : WinRepository,
    Logger by JUtiltLogger("AspeKt-FileWinRepository") {
    private val winTableState = MutableStateFlow<WinTable?>(null)

    private fun isAccepted(winTable: WinTable): Boolean {
        val problems = winTable.findProblems()
        if (problems.isEmpty()) return true
        error { "The wins file has an error, duels are closed: ${problems.joinToString()}" }
        return false
    }

    override fun isReady(): Boolean = winTableState.value != null

    override fun findWins(id: PlayerId): Int? = winTableState.value?.countWins(id)

    override fun addWin(id: PlayerId): Result<Unit> {
        val winTable = winTableState.updateAndGet { winTable -> winTable?.withWin(id) }
            ?: return Result.failure(IllegalStateException("The wins file is unreadable"))
        queuedTextFile.write(stringFormat.encodeToString(winTable))
        return Result.success(Unit)
    }

    override fun reload() {
        val storedText = queuedTextFile.find()
        queuedTextFile.retryWrite()
        winTableState.value = storedText
            .mapCatching { text ->
                if (text == null) WinTable() else stringFormat.decodeFromString<WinTable>(text)
            }
            .onFailure { t -> error(t) { "Could not read the wins file, duels are closed: ${t.message}" } }
            .getOrNull()
            ?.takeIf(::isAccepted)
    }
}
