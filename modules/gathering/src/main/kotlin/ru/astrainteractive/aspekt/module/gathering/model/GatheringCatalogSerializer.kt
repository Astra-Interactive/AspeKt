package ru.astrainteractive.aspekt.module.gathering.model

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlInput
import com.charleskorn.kaml.YamlMap
import com.charleskorn.kaml.YamlNode
import com.charleskorn.kaml.YamlScalar
import com.charleskorn.kaml.YamlTaggedNode
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import ru.astrainteractive.klibs.mikro.core.util.tryCast
import kotlin.Result.Companion.success

internal object GatheringCatalogSerializer : KSerializer<GatheringCatalog> {
    private const val ID_KEY = "id"
    private val gatheringByIdSerializer = MapSerializer(GatheringId.serializer(), Gathering.serializer())

    override val descriptor: SerialDescriptor = gatheringByIdSerializer.descriptor

    private fun addId(node: YamlNode, id: GatheringId): YamlNode {
        val content = if (node is YamlTaggedNode) node.innerNode else node
        if (content !is YamlMap) return node
        val entries = buildMap {
            putAll(content.entries.filterKeys { key -> key.content != ID_KEY })
            put(YamlScalar(ID_KEY, content.path), YamlScalar(id.value, content.path))
        }
        return YamlMap(entries, content.path)
    }

    private fun decodeGathering(yaml: Yaml, id: GatheringId, node: YamlNode): Result<Gathering> {
        if (!id.value.matches(GatheringId.PATTERN)) {
            val message = "'${id.value}' is not an id, use latin letters, digits, '_', '-', '.' and '+'"
            return Result.failure(GatheringIdError(message))
        }
        return runCatching { yaml.decodeFromYamlNode(Gathering.serializer(), addId(node, id)) }
            .fold(
                onSuccess = ::success,
                onFailure = { t ->
                    val gatheringError = when (t) {
                        is IllegalArgumentException -> GatheringValueError("A value is wrong: ${t.message}", t)
                        else -> GatheringUnknownError("Could not decode the values: $t", t)
                    }
                    Result.failure(gatheringError)
                }
            )
    }

    override fun serialize(encoder: Encoder, value: GatheringCatalog) {
        gatheringByIdSerializer.serialize(encoder, value.gatherings.associateBy(Gathering::id))
    }

    override fun deserialize(decoder: Decoder): GatheringCatalog {
        val input = decoder.tryCast<YamlInput>()
            ?: throw SerializationException("The gatherings are read from YAML only")
        val resultById = input.node.tryCast<YamlMap>()
            ?.entries
            .orEmpty()
            .mapKeys { entry -> GatheringId(entry.key.content) }
            .mapValues { entry ->
                decodeGathering(
                    yaml = input.yaml,
                    id = entry.key,
                    node = entry.value
                )
            }
        return GatheringCatalog(
            gatherings = resultById.values.mapNotNull(Result<Gathering>::getOrNull),
            errorById = buildMap {
                resultById.forEach { (id, result) ->
                    val gatheringError = result.exceptionOrNull()?.tryCast<GatheringError>()
                    if (gatheringError != null) put(id, gatheringError)
                }
            }
        )
    }
}
