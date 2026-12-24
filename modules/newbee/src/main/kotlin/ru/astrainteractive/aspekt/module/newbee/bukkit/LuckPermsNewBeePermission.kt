package ru.astrainteractive.aspekt.module.newbee.bukkit

import net.luckperms.api.LuckPerms
import net.luckperms.api.model.user.User
import net.luckperms.api.node.metadata.NodeMetadataKey
import ru.astrainteractive.aspekt.module.newbee.api.NewBeePermission
import ru.astrainteractive.astralibs.server.permission.LuckPermsProvider
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.toJavaDuration

internal class LuckPermsNewBeePermission(
    private val luckPermsProvider: LuckPermsProvider
) : NewBeePermission, Logger by JUtiltLogger("AspeKt-LuckPermsNewBeePermission") {
    private var isAbsenceReported = false

    private fun findLuckPerms(): LuckPerms? {
        return luckPermsProvider.provide()
            .onSuccess { _ -> isAbsenceReported = false }
            .onFailure { _ ->
                if (!isAbsenceReported) {
                    error { "LuckPerms is not installed or not enabled, new players get no permissions" }
                }
                isAbsenceReported = true
            }
            .getOrNull()
    }

    private fun revokeFrom(user: User) {
        user.transientData().clear { node -> node.getMetadata(Marker.key).isPresent }
    }

    override fun grant(playerUuid: UUID, permissions: List<String>, duration: Duration): Boolean {
        val luckPerms = findLuckPerms() ?: return false
        val user = luckPerms.userManager.getUser(playerUuid)
        if (user == null) {
            error { "LuckPerms has not loaded player $playerUuid, the player gets no permissions" }
            return false
        }
        revokeFrom(user)
        permissions.forEach { permission ->
            val node = luckPerms.nodeBuilderRegistry.forKey(permission)
                .value(true)
                .expiry(duration.toJavaDuration())
                .withMetadata(Marker.key, MARKER)
                .build()
            user.transientData().add(node)
        }
        return true
    }

    override fun revoke(playerUuid: UUID) {
        findLuckPerms()
            ?.userManager
            ?.getUser(playerUuid)
            ?.let(::revokeFrom)
    }

    override fun revokeAll() {
        findLuckPerms()
            ?.userManager
            ?.loadedUsers
            ?.forEach(::revokeFrom)
    }

    private object Marker {
        val key: NodeMetadataKey<String> = NodeMetadataKey.of(MARKER, String::class.java)
    }

    companion object {
        private const val MARKER = "aspekt-newbee"
    }
}
