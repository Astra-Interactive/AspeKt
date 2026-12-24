package ru.astrainteractive.aspekt.module.pvpguard.bukkit.event.fake

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.Server
import org.bukkit.entity.Arrow
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.entity.TNTPrimed
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.event.HandlerList
import org.bukkit.event.Listener
import org.bukkit.plugin.EventExecutor
import org.bukkit.plugin.Plugin
import org.bukkit.plugin.PluginManager
import org.bukkit.plugin.RegisteredListener
import org.bukkit.projectiles.ProjectileSource
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Modifier
import java.lang.reflect.Proxy
import java.util.UUID
import java.util.logging.Logger

internal class FakeServer {
    private val pluginManager: PluginManager = createProxy { method, args ->
        when (method.name) {
            "registerEvent" -> registerEvent(
                eventClass = args[0] as Class<*>,
                listener = args[1] as Listener,
                priority = args[2] as EventPriority,
                executor = args[3] as EventExecutor,
                registeringPlugin = args[4] as Plugin,
                ignoreCancelled = args[5] as Boolean
            )

            else -> throwUnsupported(method)
        }
    }

    private val offlinePlayer: OfflinePlayer = createProxy { method, _ ->
        when (method.name) {
            "isOnline" -> true
            else -> throwUnsupported(method)
        }
    }

    private val server: Server = createProxy { method, _ ->
        when (method.name) {
            "getPluginManager" -> pluginManager
            "getLogger" -> Logger.getLogger(SERVER_NAME)
            "getName" -> SERVER_NAME
            "getBukkitVersion" -> BUKKIT_VERSION
            "isPrimaryThread" -> true
            "getCurrentTick" -> CURRENT_TICK
            "getOfflinePlayer" -> offlinePlayer
            else -> throwUnsupported(method)
        }
    }

    val plugin: Plugin = createProxy { method, _ ->
        when (method.name) {
            "getServer" -> server
            "isEnabled" -> true
            else -> throwUnsupported(method)
        }
    }

    private inline fun <reified T : Any> createProxy(crossinline answer: (Method, List<Any>) -> Any?): T {
        val handler = InvocationHandler { proxy, method, args ->
            when (method.name) {
                "equals" -> args?.single() === proxy
                "hashCode" -> System.identityHashCode(proxy)
                "toString" -> PROXY_NAME
                else -> answer.invoke(method, args?.toList().orEmpty())
            }
        }
        return Proxy.newProxyInstance(
            T::class.java.classLoader,
            arrayOf(T::class.java),
            handler
        ) as T
    }

    private fun throwUnsupported(method: Method): Nothing {
        val call = "${method.declaringClass.simpleName}.${method.name}"
        throw UnsupportedOperationException("FakeServer does not answer $call")
    }

    private fun findHandlerList(eventClass: Class<*>): HandlerList {
        val handlerListGetter = generateSequence<Class<*>>(eventClass) { current -> current.superclass }
            .firstNotNullOf { current ->
                current.declaredMethods.firstOrNull { method ->
                    method.name == HANDLER_LIST_GETTER && Modifier.isStatic(method.modifiers)
                }
            }
        return handlerListGetter.invoke(null) as HandlerList
    }

    private fun registerEvent(
        eventClass: Class<*>,
        listener: Listener,
        priority: EventPriority,
        executor: EventExecutor,
        registeringPlugin: Plugin,
        ignoreCancelled: Boolean
    ) {
        val registration = RegisteredListener(
            listener,
            executor,
            priority,
            registeringPlugin,
            ignoreCancelled
        )
        findHandlerList(eventClass).register(registration)
    }

    fun callEvent(event: Event) {
        event.handlers.registeredListeners.forEach { registration -> registration.callEvent(event) }
    }

    fun createPlayer(uuid: UUID, uniqueIdFails: Boolean = false): Player {
        return createProxy { method, _ ->
            when (method.name) {
                "getUniqueId" -> if (uniqueIdFails) error("uniqueId is unavailable") else uuid
                "getPassengers" -> emptyList<Entity>()
                else -> throwUnsupported(method)
            }
        }
    }

    fun createArrow(shooter: ProjectileSource?, ownerUniqueId: UUID?): Arrow {
        return createProxy { method, _ ->
            when (method.name) {
                "getUniqueId" -> ARROW_ID
                "getShooter" -> shooter
                "getOwnerUniqueId" -> ownerUniqueId
                else -> throwUnsupported(method)
            }
        }
    }

    fun createTnt(source: Entity?): TNTPrimed {
        return createProxy { method, _ ->
            when (method.name) {
                "getUniqueId" -> TNT_ID
                "getSource" -> source
                else -> throwUnsupported(method)
            }
        }
    }

    private companion object {
        const val HANDLER_LIST_GETTER = "getHandlerList"
        const val PROXY_NAME = "FakeServerProxy"
        const val SERVER_NAME = "FakeServer"
        const val BUKKIT_VERSION = "26.1.2-R0.1-SNAPSHOT"
        const val CURRENT_TICK = 100
        val ARROW_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440051")
        val TNT_ID: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440052")

        init {
            Bukkit.setServer(FakeServer().server)
        }
    }
}
