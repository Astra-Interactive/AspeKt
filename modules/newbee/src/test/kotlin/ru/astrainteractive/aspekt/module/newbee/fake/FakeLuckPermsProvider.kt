package ru.astrainteractive.aspekt.module.newbee.fake

import net.luckperms.api.LuckPerms
import ru.astrainteractive.astralibs.server.permission.LuckPermsProvider

internal class FakeLuckPermsProvider(
    var luckPerms: LuckPerms?
) : LuckPermsProvider {
    override fun provide(): Result<LuckPerms> {
        val available = luckPerms ?: return Result.failure(IllegalStateException("LuckPerms is not installed"))
        return Result.success(available)
    }
}
