package ru.astrainteractive.aspekt.module.claims.api.krate

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import ru.astrainteractive.aspekt.module.claims.api.model.ClaimChunk
import ru.astrainteractive.aspekt.module.claims.api.util.uniqueWorldKey
import ru.astrainteractive.astralibs.util.YamlStringFormat
import ru.astrainteractive.klibs.mikro.core.dispatchers.DefaultKotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import java.io.File
import java.nio.file.Files
import java.util.UUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class KrateClaimsRepositoryTest {
    private val folder: File = Files.createTempDirectory("claims_krate_test").toFile()

    @AfterTest
    fun cleanup() {
        folder.deleteRecursively()
    }

    private fun dispatchers(testScope: TestScope): KotlinDispatchers {
        return object : KotlinDispatchers by DefaultKotlinDispatchers {
            override val IO: CoroutineDispatcher = StandardTestDispatcher(testScope.testScheduler)
        }
    }

    private fun repository(testScope: TestScope): KrateClaimsRepository {
        return KrateClaimsRepository(
            folder = folder,
            stringFormat = YamlStringFormat(),
            dispatchers = dispatchers(testScope),
            ioScope = testScope.backgroundScope
        )
    }

    private fun brokenSiblings(): List<File> {
        return folder.listFiles().orEmpty().filter { sibling -> sibling.extension == BROKEN_EXTENSION }
    }

    private fun buildClaimChunk(): ClaimChunk {
        return ClaimChunk(
            x = 1,
            z = 2,
            worldName = "world",
            flags = emptyMap(),
            chunkKey = 3L
        )
    }

    @Test
    fun GIVEN_broken_claim_file_WHEN_chunk_is_saved_THEN_copy_is_kept_and_owner_is_found_after_reopen(): TestResult {
        return runTest {
            val uuid = UUID.randomUUID()
            folder.resolve("$uuid.yml").writeText(BROKEN_CONTENT)
            val chunk = buildClaimChunk()

            val saveResult = repository(this).saveChunk(uuid, chunk)

            assertTrue(saveResult.isSuccess)
            val brokenCopies = brokenSiblings()
            assertEquals(1, brokenCopies.size)
            assertEquals(BROKEN_CONTENT, brokenCopies.single().readText())

            val reopenedRepository = repository(this)
            reopenedRepository.requireKrate(uuid)
            runCurrent()

            assertEquals(uuid, reopenedRepository.findOwnerUuid(chunk.uniqueWorldKey))
        }
    }

    @Test
    fun GIVEN_non_uuid_file_WHEN_repository_is_reopened_THEN_claim_is_loaded_and_file_is_kept(): TestResult {
        return runTest {
            val uuid = UUID.randomUUID()
            val chunk = buildClaimChunk()
            val saveResult = repository(this).saveChunk(uuid, chunk)
            assertTrue(saveResult.isSuccess)
            folder.resolve(NOT_UUID_FILE_NAME).writeText(VALID_TEXT)

            val reopenedRepository = repository(this)
            runCurrent()

            assertEquals(uuid, reopenedRepository.findOwnerUuid(chunk.uniqueWorldKey))
            assertEquals(1, reopenedRepository.allKrates.size)
            assertEquals(VALID_TEXT, folder.resolve(NOT_UUID_FILE_NAME).readText())
        }
    }

    private companion object {
        const val BROKEN_EXTENSION = "broken"
        const val BROKEN_CONTENT = "ownerUUID: [unclosed"
        const val NOT_UUID_FILE_NAME = "not_a_uuid.yml"
        const val VALID_TEXT = "a: b"
    }
}
