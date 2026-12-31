package ru.astrainteractive.aspekt.core.plugin.model

import ru.astrainteractive.astralibs.server.permission.Permission

enum class PluginPermission(override val value: String) : Permission {
    RELOAD("aspekt.reload"),
    TELL_CHAT("aspekt.tellchat"),
    MAX_ONLINE("aspekt.maxonline"),
    ATEM_FRAME("aspekt.atemframe"),
    JAIL_LIST("aspekt.jail.list"),
    JAIL_CREATE("aspekt.jail.create"),
    JAIL_DELETE("aspekt.jail.delete"),
    JAIL_INMATE("aspekt.jail.inmate"),
    JAIL_FREE("aspekt.jail.free"),
    DUEL_SET("aspekt.duel.set"),
    ENTITIES("aspekt.entities"),
    ADMIN_CLAIM("aspekt.admin_claim"),
    FORCE_PLAYER_SWEAR("aspekt.set_swear.admin"),
    SET_BALANCE("aspekt.economy.set"),
    RTP_BYPASS("aspekt.rtpbypass"),
    GATHERING_MANAGE("aspekt.gathering.manage"),
    PLOT_CLAIM("aspekt.plot.claim"),
    PLOT_NPC("aspekt.plot.npc"),

    SET_HOME("aspekt.sethome"),
    DEL_HOME("aspekt.delhome"),
    HOME("aspekt.home"),
}
