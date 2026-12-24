package ru.astrainteractive.aspekt.module.duel.fight.util

import org.bukkit.damage.DamageSource
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.event.entity.EntityDamageEvent.DamageCause
import ru.astrainteractive.aspekt.module.pvpguard.api.model.PlayerId
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Proxy

internal inline fun <reified T : Any> fakeOf(answers: Map<String, Any?> = emptyMap()): T {
    val handler = InvocationHandler { proxy, method, args ->
        when (method.name) {
            "hashCode" -> System.identityHashCode(proxy)
            "equals" -> proxy === args?.singleOrNull()
            "toString" -> T::class.java.simpleName
            else -> answers[method.name]
        }
    }
    return Proxy.newProxyInstance(
        T::class.java.classLoader,
        arrayOf<Class<*>>(T::class.java),
        handler
    ) as T
}

internal fun playerOf(id: PlayerId): Player {
    val answers = buildMap<String, Any?> { put("getUniqueId", id.uuid) }
    return fakeOf(answers = answers)
}

internal fun damageSourceOf(causingEntity: Entity?): DamageSource {
    val answers = buildMap<String, Any?> { put("getCausingEntity", causingEntity) }
    return fakeOf(answers = answers)
}

internal fun damageEvent(cause: DamageCause, causingEntity: Entity?): EntityDamageEvent {
    val victimDamage = 4.0
    return EntityDamageEvent(
        fakeOf<Player>(),
        cause,
        damageSourceOf(causingEntity),
        victimDamage
    )
}

internal fun entityDamageEvent(
    damager: Entity,
    cause: DamageCause,
    causingEntity: Entity?
): EntityDamageByEntityEvent {
    val victimDamage = 4.0
    return EntityDamageByEntityEvent(
        damager,
        fakeOf<Player>(),
        cause,
        damageSourceOf(causingEntity),
        victimDamage
    )
}
