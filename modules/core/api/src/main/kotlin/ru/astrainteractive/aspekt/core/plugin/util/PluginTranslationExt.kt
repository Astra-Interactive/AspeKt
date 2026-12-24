@file:Suppress("TooManyFunctions")

package ru.astrainteractive.aspekt.core.plugin.util

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.JoinConfiguration
import ru.astrainteractive.aspekt.core.plugin.model.PluginTranslation
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.localization.component.replaceAll
import java.text.DecimalFormat
import kotlin.time.Duration

fun PluginTranslation.Gathering.timeLeft(duration: Duration): LocalizableComponent {
    val parts = duration.toComponents { days, hours, minutes, seconds, _ ->
        buildList {
            if (days > 0) add(timeDays.replace("%count%", days.toString()))
            if (hours > 0) add(timeHours.replace("%count%", hours.toString()))
            if (minutes > 0) add(timeMinutes.replace("%count%", minutes.toString()))
            if (seconds > 0 || isEmpty()) add(timeSeconds.replace("%count%", seconds.toString()))
        }
    }
    return LocalizableComponent { locale ->
        Component.join(
            JoinConfiguration.separator(Component.space()),
            parts.map { part -> part.toComponent(locale) }
        )
    }
}

fun PluginTranslation.Gathering.approaching(name: LocalizableComponent, timeLeft: Duration): LocalizableComponent {
    return approaching.replaceAll(
        PlaceholderReplacement("%name%", name),
        PlaceholderReplacement("%time%", timeLeft(timeLeft))
    )
}

fun PluginTranslation.Gathering.started(name: LocalizableComponent, timeLeft: Duration): LocalizableComponent {
    return started.replaceAll(
        PlaceholderReplacement("%name%", name),
        PlaceholderReplacement("%time%", timeLeft(timeLeft))
    )
}

fun PluginTranslation.Gathering.ended(name: LocalizableComponent): LocalizableComponent {
    return ended.replace("%name%", name)
}

fun PluginTranslation.Gathering.statusRunning(name: LocalizableComponent, timeLeft: Duration): LocalizableComponent {
    return statusRunning.replaceAll(
        PlaceholderReplacement("%name%", name),
        PlaceholderReplacement("%time%", timeLeft(timeLeft))
    )
}

fun PluginTranslation.Gathering.statusNext(
    name: LocalizableComponent,
    start: String,
    timeZone: String,
    timeLeft: Duration
): LocalizableComponent {
    return statusNext.replaceAll(
        PlaceholderReplacement("%name%", name),
        PlaceholderReplacement.plain("%start%", start),
        PlaceholderReplacement.plain("%zone%", timeZone),
        PlaceholderReplacement("%time%", timeLeft(timeLeft))
    )
}

fun PluginTranslation.Gathering.startDone(name: LocalizableComponent, timeLeft: Duration): LocalizableComponent {
    return startDone.replaceAll(
        PlaceholderReplacement("%name%", name),
        PlaceholderReplacement("%time%", timeLeft(timeLeft))
    )
}

fun PluginTranslation.Gathering.scheduledStartCounted(start: String): LocalizableComponent {
    return scheduledStartCounted.replace("%start%", start)
}

fun PluginTranslation.Gathering.replacementPlanned(name: LocalizableComponent, start: String): LocalizableComponent {
    return replacementPlanned.replaceAll(
        PlaceholderReplacement("%name%", name),
        PlaceholderReplacement.plain("%start%", start)
    )
}

fun PluginTranslation.Gathering.alreadyRunning(id: String): LocalizableComponent {
    return alreadyRunning.replace("%id%", id)
}

fun PluginTranslation.Gathering.notFound(id: String, knownIds: String): LocalizableComponent {
    return notFound.replaceAll(
        PlaceholderReplacement.plain("%id%", id),
        PlaceholderReplacement.plain("%ids%", knownIds)
    )
}

fun PluginTranslation.Gathering.overlapped(name: LocalizableComponent, start: String): LocalizableComponent {
    return overlapped.replaceAll(
        PlaceholderReplacement("%name%", name),
        PlaceholderReplacement.plain("%start%", start)
    )
}

fun PluginTranslation.Gathering.wrongDuration(duration: String): LocalizableComponent {
    return wrongDuration.replace("%duration%", duration)
}

fun PluginTranslation.Gathering.stopDone(id: String): LocalizableComponent {
    return stopDone.replace("%id%", id)
}

fun PluginTranslation.PlaytimeReward.rewarded(amount: Number): LocalizableComponent {
    return rewarded.replace(
        "%amount%",
        DecimalFormat("0.00").format(amount)
    )
}

fun PluginTranslation.Rtp.lowTickTime(tps: Double): LocalizableComponent {
    return lowTickTime.replace("%tps%", tps.toInt().toString())
}

fun PluginTranslation.Tpa.requestDenied(denier: String): LocalizableComponent {
    return requestDenied.replace("%player%", denier)
}

fun PluginTranslation.Tpa.requestTpa(requester: String): LocalizableComponent {
    return requestTpa.replace("%player%", requester)
}

fun PluginTranslation.Tpa.requestTpaHere(requester: String): LocalizableComponent {
    return requestTpaHere.replace("%player%", requester)
}

fun PluginTranslation.Homes.limitReached(limit: Int): LocalizableComponent {
    return limitReached.replace("%limit%", limit.toString())
}

fun PluginTranslation.Jails.list(jails: String): LocalizableComponent {
    return list.replace("%jails%", jails)
}

fun PluginTranslation.Jails.created(name: String): LocalizableComponent {
    return created.replace("%jail%", name)
}

fun PluginTranslation.Jails.deleted(name: String): LocalizableComponent {
    return deleted.replace("%jail%", name)
}

fun PluginTranslation.Jails.inmateJailed(name: String, jail: String): LocalizableComponent {
    return inmateJailed.replaceAll(
        PlaceholderReplacement.plain("%jail%", jail),
        PlaceholderReplacement.plain("%name%", name)
    )
}

fun PluginTranslation.Jails.inmateReleased(name: String): LocalizableComponent {
    return inmateReleased.replace("%name%", name)
}

fun PluginTranslation.Jails.hasInmates(name: String): LocalizableComponent {
    return hasInmates.replace("%jail%", name)
}

fun PluginTranslation.Jails.jailed(time: Duration): LocalizableComponent {
    return jailed.replace("%time%", time.toString())
}

fun PluginTranslation.Economy.balance(amount: Number): LocalizableComponent {
    return balance.replace(
        "%balance%",
        DecimalFormat("0.00").format(amount)
    )
}

fun PluginTranslation.Economy.currencies(value: String): LocalizableComponent {
    return currencies.replace("%currencies%", value)
}

fun PluginTranslation.Economy.topItem(index: Int, name: String, balance: Number): LocalizableComponent {
    return topItem.replaceAll(
        PlaceholderReplacement.plain("%index%", "$index"),
        PlaceholderReplacement.plain("%name%", name),
        PlaceholderReplacement.plain("%balance%", DecimalFormat("0.00").format(balance))
    )
}

fun PluginTranslation.ChatGame.solveRiddle(quiz: LocalizableComponent): LocalizableComponent {
    return solveRiddle.replace("%quiz%", quiz)
}

fun PluginTranslation.ChatGame.solveExample(quiz: String): LocalizableComponent {
    return solveExample.replace("%quiz%", quiz)
}

fun PluginTranslation.ChatGame.solveAnagram(quiz: String): LocalizableComponent {
    return solveAnagram.replace("%quiz%", quiz)
}

fun PluginTranslation.ChatGame.solveQuadratic(quiz: String): LocalizableComponent {
    return solveQuadratic.replace("%quiz%", quiz)
}

fun PluginTranslation.ChatGame.moneyRewarded(player: String, amount: Number): LocalizableComponent {
    return moneyRewarded.replaceAll(
        PlaceholderReplacement.plain("%player%", player),
        PlaceholderReplacement.plain("%amount%", DecimalFormat("0.00").format(amount))
    )
}

fun PluginTranslation.MoneyAdvancement.challengeCompleted(money: Number): LocalizableComponent {
    return challengeCompleted.replace(
        "%money%",
        DecimalFormat("0.00").format(money)
    )
}

fun PluginTranslation.MoneyAdvancement.goalCompleted(money: Number): LocalizableComponent {
    return goalCompleted.replace(
        "%money%",
        DecimalFormat("0.00").format(money)
    )
}

fun PluginTranslation.MoneyAdvancement.taskCompleted(money: Number): LocalizableComponent {
    return taskCompleted.replace(
        "%money%",
        DecimalFormat("0.00").format(money)
    )
}

fun PluginTranslation.MoneyDrop.pickedUp(amount: Number): LocalizableComponent {
    return pickedUp.replace("{AMOUNT}", DecimalFormat("0.00").format(amount))
}

private fun PluginTranslation.NewBee.period(newBeeDuration: Duration): LocalizableComponent {
    return newBeeDuration.toComponents { wholeMinutes, seconds, _ ->
        if (seconds == 0) {
            minutes.replace("%minutes%", wholeMinutes.toString())
        } else {
            minutesAndSeconds.replaceAll(
                PlaceholderReplacement.plain("%minutes%", wholeMinutes.toString()),
                PlaceholderReplacement.plain("%seconds%", seconds.toString())
            )
        }
    }
}

fun PluginTranslation.NewBee.welcomeBack(newBeeDuration: Duration): LocalizableComponent {
    return welcomeBack.replace("%duration%", period(newBeeDuration))
}

fun PluginTranslation.NewBee.welcomeOther(newBeeDuration: Duration): LocalizableComponent {
    return welcomeOther.replace("%duration%", period(newBeeDuration))
}

fun PluginTranslation.Claim.actionBlocked(action: String): LocalizableComponent {
    return actionBlocked.replace("%action%", action)
}

fun PluginTranslation.Swear.enabledFor(name: String): LocalizableComponent {
    return enabledFor.replace("{player}", name)
}

fun PluginTranslation.Swear.disabledFor(name: String): LocalizableComponent {
    return disabledFor.replace("{player}", name)
}

fun PluginTranslation.Duel.queued(position: Int): LocalizableComponent {
    return queued.replace("%position%", position.toString())
}

fun PluginTranslation.Duel.countdown(opponent: String, seconds: Int): LocalizableComponent {
    return countdown.replaceAll(
        PlaceholderReplacement.plain("%player%", opponent),
        PlaceholderReplacement.plain("%seconds%", seconds.toString())
    )
}

fun PluginTranslation.Duel.victory(opponent: String): LocalizableComponent {
    return victory.replace("%player%", opponent)
}

fun PluginTranslation.Duel.defeat(opponent: String): LocalizableComponent {
    return defeat.replace("%player%", opponent)
}

fun PluginTranslation.Duel.pointSaved(point: String): LocalizableComponent {
    return pointSaved.replace("%point%", point)
}

fun PluginTranslation.Duel.arenaTooLow(minHeight: Int): LocalizableComponent {
    return arenaTooLow.replace("%blocks%", minHeight.toString())
}
