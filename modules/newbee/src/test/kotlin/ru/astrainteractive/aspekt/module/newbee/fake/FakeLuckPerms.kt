package ru.astrainteractive.aspekt.module.newbee.fake

import net.luckperms.api.LuckPerms
import net.luckperms.api.model.data.DataMutateResult
import net.luckperms.api.model.data.DataType
import net.luckperms.api.model.data.NodeMap
import net.luckperms.api.model.user.User
import net.luckperms.api.model.user.UserManager
import net.luckperms.api.node.Node
import net.luckperms.api.node.NodeBuilder
import net.luckperms.api.node.NodeBuilderRegistry
import net.luckperms.api.node.ScopedNode
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.util.Collections
import java.util.IdentityHashMap
import java.util.Optional
import java.util.UUID
import java.util.function.Predicate

internal class FakeLuckPerms {
    private val users = mutableMapOf<UUID, User>()
    private val nodesByType = mutableMapOf<DataType, MutableMap<UUID, MutableList<Node>>>()

    private val userManager: UserManager = createProxy { method, args ->
        when (method.name) {
            "getUser" -> users[args.single() as UUID]
            "getLoadedUsers" -> {
                val identities = Collections.newSetFromMap(IdentityHashMap<User, Boolean>())
                identities.addAll(users.values)
                identities
            }
            else -> throwUnsupported(method)
        }
    }

    private val nodeBuilderRegistry: NodeBuilderRegistry = createProxy { method, args ->
        when (method.name) {
            "forKey" -> buildNodeBuilder(args.single() as String)
            else -> throwUnsupported(method)
        }
    }

    val luckPerms: LuckPerms = createProxy { method, _ ->
        when (method.name) {
            "getUserManager" -> userManager
            "getNodeBuilderRegistry" -> nodeBuilderRegistry
            else -> throwUnsupported(method)
        }
    }

    private inline fun <reified T : Any> createProxy(crossinline answer: (Method, List<Any>) -> Any?): T {
        val handler = { _: Any, method: Method, args: Array<Any>? ->
            answer.invoke(method, args?.toList().orEmpty())
        }
        return Proxy.newProxyInstance(
            T::class.java.classLoader,
            arrayOf(T::class.java),
            handler
        ) as T
    }

    private fun throwUnsupported(method: Method): Nothing {
        throw UnsupportedOperationException("FakeLuckPerms does not answer ${method.name}")
    }

    private fun buildNode(
        key: String,
        value: Boolean,
        expiry: Any?,
        metadata: Map<Any?, Any?>
    ): ScopedNode<*, *> {
        return createProxy { method, args ->
            when (method.name) {
                "getKey" -> key
                "getValue" -> value
                "getExpiryDuration" -> expiry
                "getMetadata" -> Optional.ofNullable(metadata[args.single()])
                else -> throwUnsupported(method)
            }
        }
    }

    private fun buildNodeBuilder(key: String): NodeBuilder<*, *> {
        var value = false
        var expiry: Any? = null
        val metadata = mutableMapOf<Any?, Any?>()
        lateinit var builder: NodeBuilder<*, *>
        builder = createProxy { method, args ->
            when (method.name) {
                "value" -> {
                    value = args.single() as Boolean
                    builder
                }
                "expiry" -> {
                    expiry = args.single()
                    builder
                }
                "withMetadata" -> {
                    metadata[args[0]] = args[1]
                    builder
                }
                "build" -> buildNode(
                    key,
                    value,
                    expiry,
                    metadata.toMap()
                )
                else -> throwUnsupported(method)
            }
        }
        return builder
    }

    private fun buildNodeMap(nodes: MutableList<Node>): NodeMap {
        return createProxy { method, args ->
            when (method.name) {
                "add" -> {
                    nodes.add(args.single() as Node)
                    DataMutateResult.SUCCESS
                }
                "clear" -> {
                    val predicate = args.single()
                    val test = Predicate::class.java.getMethod("test", Any::class.java)
                    nodes.removeAll { node -> test.invoke(predicate, node) as Boolean }
                }
                "toCollection" -> nodes.toList()
                else -> throwUnsupported(method)
            }
        }
    }

    private fun resolveNodes(uuid: UUID, dataType: DataType): MutableList<Node> {
        return nodesByType
            .getOrPut(dataType) { mutableMapOf() }
            .getOrPut(uuid) { mutableListOf() }
    }

    private fun buildUser(uuid: UUID): User {
        return createProxy { method, _ ->
            when (method.name) {
                "data" -> buildNodeMap(resolveNodes(uuid, DataType.NORMAL))
                "transientData" -> buildNodeMap(resolveNodes(uuid, DataType.TRANSIENT))
                else -> throwUnsupported(method)
            }
        }
    }

    fun load(uuid: UUID) {
        users.getOrPut(uuid) { buildUser(uuid) }
    }

    fun addForeign(
        uuid: UUID,
        permission: String,
        dataType: DataType
    ) {
        val node: Node = nodeBuilderRegistry.forKey(permission).value(true).build()
        resolveNodes(uuid, dataType).add(node)
    }

    fun readNodes(uuid: UUID, dataType: DataType): List<Node> {
        return resolveNodes(uuid, dataType).toList()
    }
}
