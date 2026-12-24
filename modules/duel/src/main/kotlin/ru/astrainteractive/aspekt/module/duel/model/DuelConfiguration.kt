package ru.astrainteractive.aspekt.module.duel.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class DuelConfiguration(
    @SerialName("is_enabled")
    val isEnabled: Boolean = false,
    @SerialName("arena")
    val arena: ArenaPoints = ArenaPoints(),
    @SerialName("countdown")
    val countdown: Countdown = Countdown(),
    @SerialName("time_limit")
    val timeLimit: TimeLimit = TimeLimit(),
    @SerialName("start")
    val start: Start = Start(),
    @SerialName("finish")
    val finish: Finish = Finish(),
    @SerialName("items")
    val items: Items = Items(),
    @SerialName("bounds")
    val bounds: Bounds = Bounds(),
    @SerialName("teleports")
    val teleports: Teleports = Teleports(),
    @SerialName("damage")
    val damage: Damage = Damage(),
    @SerialName("commands")
    val commands: Commands = Commands()
) {
    @Serializable
    data class Countdown(
        @SerialName("duration_seconds")
        val durationSeconds: Int = 5,
        @SerialName("can_move")
        val canMove: Boolean = false,
        @SerialName("can_use_items")
        val canUseItems: Boolean = false,
        @SerialName("quit_outcome")
        val quitOutcome: QuitOutcome = QuitOutcome.DEFEAT
    ) {
        init {
            require(durationSeconds in 0..MAX_COUNTDOWN_SECONDS) {
                "countdown.duration_seconds must be from 0 to $MAX_COUNTDOWN_SECONDS"
            }
        }

        enum class QuitOutcome { DEFEAT, NO_RESULT }

        companion object {
            private const val MAX_COUNTDOWN_SECONDS = 60
        }
    }

    @Serializable
    data class TimeLimit(
        @SerialName("duration_seconds")
        val durationSeconds: Int = 300,
        @SerialName("outcome")
        val outcome: Outcome = Outcome.DRAW
    ) {
        init {
            require(durationSeconds in 1..MAX_LIMIT_SECONDS) {
                "time_limit.duration_seconds must be from 1 to $MAX_LIMIT_SECONDS"
            }
        }

        enum class Outcome { DRAW, HEALTHIER_WINS }

        companion object {
            private const val MAX_LIMIT_SECONDS = 3600
        }
    }

    @Serializable
    data class Start(
        @SerialName("restore_health")
        val shouldRestoreHealth: Boolean = true,
        @SerialName("restore_food")
        val shouldRestoreFood: Boolean = true,
        @SerialName("remove_effects")
        val shouldRemoveEffects: Boolean = true
    )

    @Serializable
    data class Finish(
        @SerialName("restore_loser_health")
        val shouldRestoreLoserHealth: Boolean = true
    )

    @Serializable
    data class Items(
        @SerialName("spend_durability")
        val shouldSpendDurability: Boolean = false,
        @SerialName("can_drop")
        val canDrop: Boolean = false,
        @SerialName("can_pick_up")
        val canPickUp: Boolean = false,
        @SerialName("can_throw_trident_without_loyalty")
        val canThrowTridentWithoutLoyalty: Boolean = false
    )

    @Serializable
    data class Bounds(
        @SerialName("behaviour")
        val behaviour: Behaviour = Behaviour.WALL
    ) {
        enum class Behaviour { WALL, DEFEAT }
    }

    @Serializable
    data class Teleports(
        @SerialName("can_use_ender_pearl")
        val canUseEnderPearl: Boolean = true,
        @SerialName("can_use_chorus_fruit")
        val canUseChorusFruit: Boolean = true
    )

    @Serializable
    data class Damage(
        @SerialName("passing_causes")
        val passingCauses: Set<Cause> = setOf(
            Cause.POISON,
            Cause.WITHER,
            Cause.FIRE_TICK,
            Cause.MAGIC
        )
    ) {
        enum class Cause {
            POISON,
            WITHER,
            FIRE_TICK,
            MAGIC,
            FIRE,
            LAVA,
            HOT_FLOOR,
            CAMPFIRE,
            FALL,
            FLY_INTO_WALL,
            DROWNING,
            FREEZE,
            STARVATION,
            CONTACT,
            SUFFOCATION,
            BLOCK_EXPLOSION,
            LIGHTNING
        }
    }

    @Serializable
    data class Commands(
        @SerialName("allowed")
        val allowed: List<String> = listOf("duel leave")
    ) {
        init {
            require(allowed.none { command -> command.trim().removePrefix("/").isBlank() }) {
                "commands.allowed must not hold an entry without a command"
            }
        }
    }
}
