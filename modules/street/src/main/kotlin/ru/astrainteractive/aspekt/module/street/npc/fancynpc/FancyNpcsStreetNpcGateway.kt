package ru.astrainteractive.aspekt.module.street.npc.fancynpc

import de.oliver.fancynpcs.api.FancyNpcsPlugin
import de.oliver.fancynpcs.api.Npc
import de.oliver.fancynpcs.api.NpcData
import de.oliver.fancynpcs.api.NpcManager
import de.oliver.fancynpcs.api.actions.ActionTrigger
import de.oliver.fancynpcs.api.actions.NpcAction
import de.oliver.fancynpcs.api.events.NpcsLoadedEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.bukkit.Location
import org.bukkit.plugin.Plugin
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import ru.astrainteractive.aspekt.module.street.npc.api.StreetNpcGateway
import ru.astrainteractive.aspekt.module.street.npc.model.RemoveNpcResult
import ru.astrainteractive.aspekt.module.street.npc.model.StreetNpc
import ru.astrainteractive.aspekt.module.street.npc.model.StreetNpcKind
import ru.astrainteractive.aspekt.module.street.util.toLocation
import ru.astrainteractive.aspekt.module.street.util.toStreetPosition
import ru.astrainteractive.astralibs.event.flowEvent
import ru.astrainteractive.klibs.mikro.core.coroutines.propagateCancellationException
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.util.UUID

internal class FancyNpcsStreetNpcGateway(
    plugin: Plugin,
    private val dispatchers: KotlinDispatchers,
    private val ioScope: CoroutineScope
) : StreetNpcGateway,
    Logger by JUtiltLogger("AspeKt-FancyNpcsStreetNpcGateway") {
    private val npcManager: NpcManager
        get() = FancyNpcsPlugin.get().npcManager

    override val loadedEvents: Flow<Unit> = flowEvent<NpcsLoadedEvent>(plugin).map { }

    private fun toNpcName(ownerId: PlayerId, kind: StreetNpcKind): String {
        return "aspekt_street_${ownerId.uuid}_${kind.label}"
    }

    private fun findNpc(ownerId: PlayerId, kind: StreetNpcKind): Npc? = npcManager.getNpc(toNpcName(ownerId, kind))

    private fun toStreetNpc(npc: Npc): StreetNpc? {
        val match = NPC_NAME.matchEntire(npc.data.name) ?: return null
        val (rawOwnerId, label) = match.destructured
        val ownerId = runCatching { UUID.fromString(rawOwnerId) }.getOrNull() ?: return null
        val kind = StreetNpcKind.entries.firstOrNull { kind -> kind.label == label } ?: return null
        val position = npc.data.location.toStreetPosition() ?: return null
        val command = npc.data.getActions(ActionTrigger.ANY_CLICK).firstOrNull()?.value()
        return StreetNpc(
            ownerId = PlayerId(ownerId),
            kind = kind,
            position = position,
            label = npc.data.displayName,
            command = command.orEmpty()
        )
    }

    private fun findClickAction(): NpcAction? = FancyNpcsPlugin.get().actionManager.getActionByName("player_command")

    private fun write(data: NpcData, npc: StreetNpc, location: Location, action: NpcAction) {
        data.setDisplayName(npc.label)
        data.setLocation(location)
        val clickAction = NpcAction.NpcActionData(
            1,
            action,
            npc.command
        )
        data.setActions(ActionTrigger.ANY_CLICK, mutableListOf(clickAction))
    }

    override fun isReady(): Boolean {
        return runCatching { npcManager.isLoaded }
            .onFailure { t -> error(t) { "Could not ask FancyNpcs whether its NPCs are loaded" } }
            .getOrDefault(false)
    }

    override fun findAll(): List<StreetNpc> {
        return runCatching { npcManager.allNpcs.mapNotNull(::toStreetNpc) }
            .onFailure { t -> error(t) { "Could not list the street NPCs" } }
            .getOrDefault(emptyList())
    }

    override fun exists(ownerId: PlayerId, kind: StreetNpcKind): Boolean {
        return runCatching { findNpc(ownerId, kind) != null }
            .onFailure { t -> error(t) { "Could not look for a street NPC" } }
            .getOrDefault(false)
    }

    override fun spawn(npc: StreetNpc, skinName: String): Boolean {
        val created = runCatching {
            val location = npc.position.toLocation() ?: return@runCatching null
            val action = findClickAction() ?: return@runCatching null
            val data = NpcData(
                toNpcName(npc.ownerId, npc.kind),
                npc.ownerId.uuid,
                location
            )
            write(
                data = data,
                npc = npc,
                location = location,
                action = action
            )
            val spawned = FancyNpcsPlugin.get().npcAdapter.apply(data)
            spawned.create()
            npcManager.registerNpc(spawned)
            spawned.spawnForAll()
            npcManager.saveNpcs(false)
            spawned
        }
            .onFailure { t -> error(t) { "Could not create a street NPC" } }
            .getOrNull()
            ?: return false
        ioScope.launch(dispatchers.IO) {
            runCatching { created.data.setSkin(skinName) }
                .propagateCancellationException()
                .onFailure { t -> warn { "The skin of $skinName is not applied: ${t.message}" } }
                .onSuccess {
                    withContext(dispatchers.Main) {
                        runCatching {
                            if (npcManager.getNpc(created.data.name) !== created) return@runCatching
                            created.removeForAll()
                            created.spawnForAll()
                            npcManager.saveNpcs(false)
                        }
                            .propagateCancellationException()
                            .onFailure { t -> error(t) { "Could not show the skin of $skinName" } }
                    }
                }
        }
        return true
    }

    override fun update(npc: StreetNpc): Boolean {
        return runCatching {
            val existing = findNpc(npc.ownerId, npc.kind)
            val location = npc.position.toLocation()
            val action = findClickAction()
            if (existing == null || location == null || action == null) {
                false
            } else {
                existing.removeForAll()
                write(
                    data = existing.data,
                    npc = npc,
                    location = location,
                    action = action
                )
                existing.spawnForAll()
                npcManager.saveNpcs(false)
                true
            }
        }
            .onFailure { t -> error(t) { "Could not update a street NPC" } }
            .getOrDefault(false)
    }

    override fun remove(ownerId: PlayerId, kind: StreetNpcKind): RemoveNpcResult {
        if (!isReady()) return RemoveNpcResult.NPCS_LOADING
        return runCatching {
            val npc = findNpc(ownerId, kind)
            if (npc == null) {
                RemoveNpcResult.MISSING
            } else {
                npc.removeForAll()
                npcManager.removeNpc(npc)
                npcManager.saveNpcs(false)
                info { "Removed the street NPC ${npc.data.name}" }
                RemoveNpcResult.REMOVED
            }
        }
            .onFailure { t -> error(t) { "Could not remove a street NPC" } }
            .getOrDefault(RemoveNpcResult.FAILED)
    }

    private companion object {
        val NPC_NAME = Regex("aspekt_street_([0-9a-f-]{36})_([a-z]+)")
    }
}
