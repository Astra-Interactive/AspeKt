package ru.astrainteractive.aspekt.core.listener.fake

import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.entity.Item
import org.bukkit.persistence.PersistentDataContainer
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.util.UUID

class FakeBukkitObjects {
    private fun throwUnsupported(method: Method): Nothing {
        val call = "${method.declaringClass.simpleName}.${method.name}"
        throw UnsupportedOperationException("FakeBukkitObjects does not answer $call")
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

    fun createItem(uuid: UUID): Item {
        return createProxy { method, _ ->
            when (method.name) {
                "getUniqueId" -> uuid
                else -> throwUnsupported(method)
            }
        }
    }

    fun createBlock(): Block {
        return createProxy { method, _ -> throwUnsupported(method) }
    }

    fun createPersistentDataContainer(entries: MutableMap<String, ByteArray>): PersistentDataContainer {
        return createProxy { method, args ->
            when (method.name) {
                "get" -> entries[(args[0] as NamespacedKey).toString()]
                "set" -> {
                    entries[(args[0] as NamespacedKey).toString()] = args[2] as ByteArray
                    Unit
                }

                "remove" -> entries.remove((args[0] as NamespacedKey).toString())
                else -> throwUnsupported(method)
            }
        }
    }

    private companion object {
        const val PROXY_NAME = "FakeBukkitObjectsProxy"
    }
}
