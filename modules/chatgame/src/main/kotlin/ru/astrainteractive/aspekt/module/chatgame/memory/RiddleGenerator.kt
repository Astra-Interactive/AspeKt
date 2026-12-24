@file:Suppress("FieldDependencyConstruction")

package ru.astrainteractive.aspekt.module.chatgame.memory

import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.aspekt.core.plugin.util.solveExample
import ru.astrainteractive.aspekt.core.plugin.util.solveQuadratic
import ru.astrainteractive.aspekt.core.plugin.util.solveRiddle
import ru.astrainteractive.aspekt.module.chatgame.model.ChatGame
import ru.astrainteractive.aspekt.module.chatgame.model.ChatGameConfig
import ru.astrainteractive.aspekt.module.chatgame.model.ChatGameData
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sqrt
import kotlin.random.Random

internal class RiddleGenerator(
    configKrate: CachedKrate<ChatGameConfig>,
    translationKrate: CachedKrate<PluginTranslation>
) : Logger by JUtiltLogger("AspeKt-RiddleGenerator") {
    private val config by configKrate
    private val translation by translationKrate
    private val anagramRiddleGenerator = AnagramRiddleGenerator(
        configKrate = configKrate,
        translationKrate = translationKrate
    )

    @Suppress("LongMethod", "CyclomaticComplexMethod", "MagicNumber")
    fun generate(instance: ChatGame): ChatGameData? {
        return when (instance) {
            is ChatGame.EquationEasy -> {
                val first = Random.nextInt(0, 99)
                val second = Random.nextInt(0, 99)
                return ChatGameData(
                    question = translation.chatGame.solveExample(
                        when (Random.nextBoolean()) {
                            true -> "x+$first=$second"
                            false -> "x-$second=-$first"
                        }
                    ),
                    answers = listOf("${second - first}"),
                    reward = instance.reward ?: config.defaultReward
                )
            }

            is ChatGame.Riddle -> ChatGameData(
                question = translation.chatGame.solveRiddle(instance.question),
                answers = listOf(instance.answer),
                reward = instance.reward ?: config.defaultReward
            )

            is ChatGame.SumOfTwo -> {
                val first = Random.nextInt(0, 200)
                val second = Random.nextInt(0, 200)
                return ChatGameData(
                    question = translation.chatGame.solveExample("$first+$second"),
                    answers = listOf("${first + second}"),
                    reward = instance.reward ?: config.defaultReward
                )
            }

            is ChatGame.TimesOfTwo -> {
                val first = Random.nextInt(0, 30)
                val second = Random.nextInt(0, 30)
                return ChatGameData(
                    question = translation.chatGame.solveExample("$first*$second"),
                    answers = listOf("${first * second}"),
                    reward = instance.reward ?: config.defaultReward
                )
            }

            is ChatGame.Anagram -> {
                anagramRiddleGenerator.generate(instance)
            }

            is ChatGame.QuadraticEquation -> {
                val nonZeroRandom = ((-12..12).toList() - 0)
                val b = nonZeroRandom.random()
                val a = nonZeroRandom.random()
                val c = nonZeroRandom.random().let { c ->
                    if (a < 0) c * c.sign else -1
                }
                val equation = buildString {
                    append(a)
                    append("x²")
                    if (a != 0 && b.sign == 1) append("+")
                    append(b)
                    append("x")
                    if (c.sign == 1 && (a != 0 || b != 0)) append("+")
                    append(c)
                }

                fun Double.roundDec(dec: Int): Double {
                    val tens = 10.0.pow(dec)
                    return kotlin.math.round(this * tens) / tens
                }

                val d = b * b - 4 * a * c
                val sqrtD = sqrt(d.toDouble())
                val root1Numerator = -b.plus(sqrtD)
                val root2Numerator = -b.minus(sqrtD)
                val root1 = root1Numerator.div(2 * a).roundDec(2)
                val root2 = root2Numerator.div(2 * a).roundDec(2)
                ChatGameData(
                    question = translation.chatGame.solveQuadratic(equation),
                    answers = listOf(root1.toString(), root2.toString()).also { roots ->
                        debug { "#generate quadratic equation $equation has roots $roots" }
                    },
                    reward = instance.reward ?: config.defaultReward
                )
            }
        }
    }
}
