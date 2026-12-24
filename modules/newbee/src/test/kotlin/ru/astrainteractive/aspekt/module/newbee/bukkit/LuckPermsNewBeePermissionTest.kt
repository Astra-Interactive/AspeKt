@file:Suppress("FunctionNaming")

package ru.astrainteractive.aspekt.module.newbee.bukkit

import net.luckperms.api.model.data.DataType
import net.luckperms.api.node.Node
import ru.astrainteractive.aspekt.module.newbee.fake.FakeLuckPerms
import ru.astrainteractive.aspekt.module.newbee.fake.FakeLuckPermsProvider
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.toJavaDuration

class LuckPermsNewBeePermissionTest {
    private val steve = UUID.fromString(STEVE_ID)
    private val alex = UUID.fromString(ALEX_ID)

    private fun createPermission(luckPerms: FakeLuckPerms): LuckPermsNewBeePermission {
        return LuckPermsNewBeePermission(FakeLuckPermsProvider(luckPerms.luckPerms))
    }

    @Test
    fun GIVEN_loaded_player_WHEN_granted_THEN_transient_nodes_have_expiry_and_saved_data_is_empty() {
        val luckPerms = FakeLuckPerms()
        luckPerms.load(steve)
        val permission = createPermission(luckPerms)

        val granted = permission.grant(
            steve,
            listOf(FIRST_PERMISSION, SECOND_PERMISSION),
            GRANT_DURATION
        )

        assertTrue(granted)
        val transientNodes = luckPerms.readNodes(steve, DataType.TRANSIENT)
        assertEquals(listOf(FIRST_PERMISSION, SECOND_PERMISSION), transientNodes.map(Node::getKey))
        assertEquals(
            listOf(GRANT_DURATION.toJavaDuration(), GRANT_DURATION.toJavaDuration()),
            transientNodes.map(Node::getExpiryDuration)
        )
        assertEquals(emptyList<Node>(), luckPerms.readNodes(steve, DataType.NORMAL))
    }

    @Test
    fun GIVEN_permissions_granted_WHEN_granted_again_with_other_list_THEN_only_new_permissions_remain() {
        val luckPerms = FakeLuckPerms()
        luckPerms.load(steve)
        val permission = createPermission(luckPerms)
        assertTrue(
            permission.grant(
                steve,
                listOf(FIRST_PERMISSION, SECOND_PERMISSION),
                GRANT_DURATION
            )
        )

        val granted = permission.grant(
            steve,
            listOf(THIRD_PERMISSION),
            GRANT_DURATION
        )

        assertTrue(granted)
        assertEquals(
            listOf(THIRD_PERMISSION),
            luckPerms.readNodes(steve, DataType.TRANSIENT).map(Node::getKey)
        )
    }

    @Test
    fun GIVEN_foreign_nodes_with_granted_key_WHEN_revoked_THEN_only_granted_nodes_are_removed() {
        val luckPerms = FakeLuckPerms()
        luckPerms.load(steve)
        val permission = createPermission(luckPerms)
        assertTrue(
            permission.grant(
                steve,
                listOf(FIRST_PERMISSION),
                GRANT_DURATION
            )
        )
        luckPerms.addForeign(
            steve,
            FIRST_PERMISSION,
            DataType.TRANSIENT
        )
        luckPerms.addForeign(
            steve,
            FIRST_PERMISSION,
            DataType.NORMAL
        )

        permission.revoke(steve)

        val transientNodes = luckPerms.readNodes(steve, DataType.TRANSIENT)
        assertEquals(listOf(FIRST_PERMISSION), transientNodes.map(Node::getKey))
        assertNull(transientNodes.single().expiryDuration)
        assertEquals(listOf(FIRST_PERMISSION), luckPerms.readNodes(steve, DataType.NORMAL).map(Node::getKey))
    }

    @Test
    fun GIVEN_two_players_granted_WHEN_revoke_all_THEN_granted_nodes_are_removed_and_foreign_nodes_stay() {
        val luckPerms = FakeLuckPerms()
        luckPerms.load(steve)
        luckPerms.load(alex)
        val permission = createPermission(luckPerms)
        assertTrue(
            permission.grant(
                steve,
                listOf(FIRST_PERMISSION),
                GRANT_DURATION
            )
        )
        assertTrue(
            permission.grant(
                alex,
                listOf(FIRST_PERMISSION),
                GRANT_DURATION
            )
        )
        luckPerms.addForeign(
            steve,
            OTHER_PERMISSION,
            DataType.TRANSIENT
        )
        luckPerms.addForeign(
            alex,
            OTHER_PERMISSION,
            DataType.NORMAL
        )

        permission.revokeAll()

        assertEquals(listOf(OTHER_PERMISSION), luckPerms.readNodes(steve, DataType.TRANSIENT).map(Node::getKey))
        assertEquals(emptyList<Node>(), luckPerms.readNodes(alex, DataType.TRANSIENT))
        assertEquals(listOf(OTHER_PERMISSION), luckPerms.readNodes(alex, DataType.NORMAL).map(Node::getKey))
    }

    @Test
    fun GIVEN_player_not_loaded_WHEN_permissions_are_granted_THEN_grant_returns_false_and_nothing_is_thrown() {
        val luckPerms = FakeLuckPerms()
        val permission = createPermission(luckPerms)

        val granted = permission.grant(
            steve,
            listOf(FIRST_PERMISSION),
            GRANT_DURATION
        )

        assertFalse(granted)
        assertEquals(emptyList<Node>(), luckPerms.readNodes(steve, DataType.TRANSIENT))
    }

    @Test
    fun GIVEN_no_luckperms_WHEN_granted_revoked_and_revoked_all_THEN_grant_returns_false_and_nothing_is_thrown() {
        val permission = LuckPermsNewBeePermission(FakeLuckPermsProvider(luckPerms = null))

        val granted = permission.grant(
            steve,
            listOf(FIRST_PERMISSION),
            GRANT_DURATION
        )
        permission.revoke(steve)
        permission.revokeAll()

        assertFalse(granted)
    }

    @Test
    fun GIVEN_luckperms_missing_at_first_WHEN_granted_after_it_is_available_THEN_grant_returns_true() {
        val luckPerms = FakeLuckPerms()
        luckPerms.load(steve)
        val provider = FakeLuckPermsProvider(luckPerms = null)
        val permission = LuckPermsNewBeePermission(provider)
        assertFalse(
            permission.grant(
                steve,
                listOf(FIRST_PERMISSION),
                GRANT_DURATION
            )
        )
        provider.luckPerms = luckPerms.luckPerms

        val granted = permission.grant(
            steve,
            listOf(FIRST_PERMISSION),
            GRANT_DURATION
        )

        assertTrue(granted)
        assertEquals(listOf(FIRST_PERMISSION), luckPerms.readNodes(steve, DataType.TRANSIENT).map(Node::getKey))
    }

    private companion object {
        const val STEVE_ID = "5e4a7f7a-0000-4000-8000-000000000011"
        const val ALEX_ID = "5e4a7f7a-0000-4000-8000-000000000012"
        const val FIRST_PERMISSION = "aspekt.newbee.first"
        const val SECOND_PERMISSION = "aspekt.newbee.second"
        const val THIRD_PERMISSION = "aspekt.newbee.third"
        const val OTHER_PERMISSION = "aspekt.other"
        val GRANT_DURATION = 10.minutes
    }
}
