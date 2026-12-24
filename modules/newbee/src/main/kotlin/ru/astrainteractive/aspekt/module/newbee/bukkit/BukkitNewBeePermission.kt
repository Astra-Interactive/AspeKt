package ru.astrainteractive.aspekt.module.newbee.bukkit

import org.bukkit.permissions.PermissionAttachment
import org.bukkit.plugin.Plugin
import org.bukkit.scheduler.BukkitTask
import ru.astrainteractive.aspekt.module.newbee.api.NewBeePermission
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private val TICK = 50.milliseconds

internal class BukkitNewBeePermission(
    private val plugin: Plugin
) : NewBeePermission {
    private val attachments = mutableMapOf<UUID, PermissionAttachment>()
    private val expirationTasks = mutableMapOf<UUID, BukkitTask>()

    override fun revoke(playerUuid: UUID) {
        expirationTasks.remove(playerUuid)?.cancel()
        attachments.remove(playerUuid)?.remove()
    }

    override fun grant(playerUuid: UUID, permissions: List<String>, duration: Duration) {
        revoke(playerUuid)
        val player = plugin.server.getPlayer(playerUuid) ?: return
        val attachment = player.addAttachment(plugin)
        permissions.forEach { permission -> attachment.setPermission(permission, true) }
        attachments[playerUuid] = attachment
        expirationTasks[playerUuid] = plugin.server.scheduler.runTaskLater(
            plugin,
            Runnable { revoke(playerUuid) },
            duration.div(TICK).toLong()
        )
    }

    override fun revokeAll() {
        attachments.keys
            .toList()
            .forEach(::revoke)
    }
}
