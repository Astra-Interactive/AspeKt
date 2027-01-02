@file:Suppress("MaxLineLength", "MaximumLineLength", "LongParameterList", "FileLength")

package ru.astrainteractive.aspekt.core.plugin.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.astralibs.command.api.exception.CommandErrorMessages
import ru.astrainteractive.astralibs.command.api.reload.ReloadMessages
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.locale.MinecraftLocales
import ru.astrainteractive.astralibs.localization.text.LocalizedText

@Serializable
data class PluginTranslation(
    @SerialName("command_error")
    val commandError: CommandError = CommandError(),
    @SerialName("reload")
    val reload: Reload = Reload(),
    @SerialName("sit")
    val sit: Sit = Sit(),
    @SerialName("claim")
    val claim: Claim = Claim(),
    @SerialName("money_advancement")
    val moneyAdvancement: MoneyAdvancement = MoneyAdvancement(),
    @SerialName("money_drop")
    val moneyDrop: MoneyDrop = MoneyDrop(),
    @SerialName("newbee")
    val newBee: NewBee = NewBee(),
    @SerialName("swear")
    val swear: Swear = Swear(),
    @SerialName("chat_game")
    val chatGame: ChatGame = ChatGame(),
    @SerialName("economy")
    val economy: Economy = Economy(),
    @SerialName("menu")
    val menu: Menu = Menu(),
    @SerialName("jails")
    val jails: Jails = Jails(),
    @SerialName("homes")
    val homes: Homes = Homes(),
    @SerialName("tpa")
    val tpa: Tpa = Tpa(),
    @SerialName("rtp")
    val rtp: Rtp = Rtp(),
    @SerialName("playtime_reward")
    val playtimeReward: PlaytimeReward = PlaytimeReward(),
    @SerialName("duel")
    val duel: Duel = Duel(),
    @SerialName("gathering")
    val gathering: Gathering = Gathering(),
    @SerialName("street")
    val street: Street = Street(),
) {
    @Serializable
    data class CommandError(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BAspeKt&7] "),
        @SerialName("no_permission")
        override val noPermission: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18У вас нет прав!")
                translation(MinecraftLocales.EN_US, "&#db2c18You don't have permission!")
            }
        ),
        @SerialName("wrong_usage")
        override val wrongUsage: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Команда введена неверно!")
                translation(MinecraftLocales.EN_US, "&#db2c18Wrong usage!")
            }
        ),
        @SerialName("only_player_command")
        val onlyPlayerCommand: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Эта команда только для игроков!")
                translation(MinecraftLocales.EN_US, "&#db2c18This command is for players only!")
            }
        ),
        @SerialName("player_not_found")
        override val playerNotFound: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Игрок не найден!")
                translation(MinecraftLocales.EN_US, "&#db2c18Player not found!")
            }
        ),
        @SerialName("invalid_argument")
        override val invalidArgument: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Неверное значение аргумента!")
                translation(MinecraftLocales.EN_US, "&#db2c18Invalid argument value!")
            }
        ),
        @SerialName("unknown_error")
        override val unknownError: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Команда не сработала: неизвестная ошибка")
                translation(MinecraftLocales.EN_US, "&#db2c18The command failed with an unknown error")
            }
        ),
    ) : CommandErrorMessages {
        override val playersOnly: LocalizableComponent
            get() = onlyPlayerCommand
    }

    @Serializable
    data class Reload(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BAspeKt&7] "),
        @SerialName("started")
        override val started: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Перезагружаю плагин")
                translation(MinecraftLocales.EN_US, "&#dbbb18Reloading the plugin")
            }
        ),
        @SerialName("completed")
        override val completed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Плагин перезагружен")
                translation(MinecraftLocales.EN_US, "&#42f596Reload complete")
            }
        ),
    ) : ReloadMessages

    @Serializable
    data class Gathering(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BСОБЫТИЕ&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BEVENT&7] ")
        },
        @SerialName("approaching")
        internal val approaching: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&6«%name%» &#1D72F2начнётся через &6%time%")
                translation(MinecraftLocales.EN_US, "&6“%name%” &#1D72F2starts in &6%time%")
            }
        ),
        @SerialName("started")
        internal val started: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&6«%name%» &#42f596начинается! Продлится &6%time%")
                translation(MinecraftLocales.EN_US, "&6“%name%” &#42f596has started! It ends in &6%time%")
            }
        ),
        @SerialName("ended")
        internal val ended: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&6«%name%» &#dbbb18заканчивается")
                translation(MinecraftLocales.EN_US, "&6“%name%” &#dbbb18is over")
            }
        ),
        @SerialName("status_running")
        internal val statusRunning: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Сейчас идёт &6«%name%»&#42f596, осталось &6%time%")
                translation(MinecraftLocales.EN_US, "&#42f596Now: &6“%name%”&#42f596, &6%time% &#42f596left")
            }
        ),
        @SerialName("status_idle")
        val statusIdle: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&7Сейчас событий нет")
                translation(MinecraftLocales.EN_US, "&7No event is running")
            }
        ),
        @SerialName("status_next")
        internal val statusNext: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#1D72F2Следующее: &6«%name%»&#1D72F2, &6%start% &7(%zone%)&#1D72F2, через &6%time%"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&#1D72F2Next: &6“%name%”&#1D72F2, &6%start% &7(%zone%)&#1D72F2, in &6%time%"
                )
            }
        ),
        @SerialName("status_nothing_scheduled")
        val statusNothingScheduled: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&7Событий по расписанию нет")
                translation(MinecraftLocales.EN_US, "&7No event is scheduled")
            }
        ),
        @SerialName("start_done")
        internal val startDone: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Вы запустили &6«%name%»&#42f596, до конца &6%time%")
                translation(MinecraftLocales.EN_US, "&#42f596You started &6“%name%”&#42f596, it ends in &6%time%")
            }
        ),
        @SerialName("scheduled_start_counted")
        internal val scheduledStartCounted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#dbbb18Это засчитано как запуск по расписанию в &6%start%&#dbbb18, второго запуска не будет"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&#dbbb18This counts as the scheduled start at &6%start%&#dbbb18, it will not start again"
                )
            }
        ),
        @SerialName("replacement_planned")
        internal val replacementPlanned: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#dbbb18Закончится раньше: в &6%start% &#dbbb18по расписанию начнётся &6«%name%» &#dbbb18и займёт его место"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&#dbbb18It ends early: &6“%name%” &#dbbb18is scheduled for &6%start% &#dbbb18and takes its place"
                )
            }
        ),
        @SerialName("already_running")
        internal val alreadyRunning: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#db2c18Уже идёт событие &6%id%&#db2c18, сначала остановите его: &6/gathering stop"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&#db2c18The event &6%id% &#db2c18is running, stop it first: &6/gathering stop"
                )
            }
        ),
        @SerialName("not_found")
        internal val notFound: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18События &6%id% &#db2c18нет. Есть: &6%ids%")
                translation(MinecraftLocales.EN_US, "&#db2c18There is no event &6%id%&#db2c18. Events: &6%ids%")
            }
        ),
        @SerialName("overlapped")
        internal val overlapped: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#db2c18В &6%start% &#db2c18начнётся &6«%name%»&#db2c18, укажите длительность короче: &6/gathering start <id> 30m"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&6“%name%” &#db2c18starts at &6%start%&#db2c18, give a shorter duration: &6/gathering start <id> 30m"
                )
            }
        ),
        @SerialName("wrong_duration")
        internal val wrongDuration: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&6%duration% &#db2c18— неверная длительность. Пример: &630m&#db2c18, &61h30m &#db2c18или &62h&#db2c18, меньше 7 дней"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&6%duration% &#db2c18is not a duration. Write it like &630m&#db2c18, &61h30m &#db2c18or &62h&#db2c18, shorter than 7 days"
                )
            }
        ),
        @SerialName("stop_done")
        internal val stopDone: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Событие &6%id% &#42f596остановлено")
                translation(MinecraftLocales.EN_US, "&#42f596The event &6%id% &#42f596is stopped")
            }
        ),
        @SerialName("unavailable")
        val unavailable: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#db2c18События приостановлены: их файл не удалось прочитать или записать, причина в консоли"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&#db2c18Events are paused: the plugin could not read or write their file, see the console"
                )
            }
        ),
        @SerialName("time_days")
        internal val timeDays: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%count% д")
            translation(MinecraftLocales.EN_US, "%count%d")
        },
        @SerialName("time_hours")
        internal val timeHours: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%count% ч")
            translation(MinecraftLocales.EN_US, "%count%h")
        },
        @SerialName("time_minutes")
        internal val timeMinutes: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%count% мин")
            translation(MinecraftLocales.EN_US, "%count%m")
        },
        @SerialName("time_seconds")
        internal val timeSeconds: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%count% с")
            translation(MinecraftLocales.EN_US, "%count%s")
        },
    )

    @Serializable
    data class PlaytimeReward(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BНАГРАДА&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BREWARD&7] ")
        },
        @SerialName("rewarded")
        internal val rewarded: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#42f596Вы получили &6%amount% &#42f596монет за время, проведённое на сервере!"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&#42f596You got &6%amount% &#42f596coins for your time on the server!"
                )
            }
        ),
    )

    @Serializable
    data class Rtp(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BRTP&7] "),
        @SerialName("max_rtp_jobs")
        val maxJobs: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "Сейчас телепортируется слишком много игроков, попробуйте чуть позже"
                )
                translation(MinecraftLocales.EN_US, "Too many players are teleporting right now, try again soon")
            }
        ),
        @SerialName("timeout")
        val timeout: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Подождите немного перед следующим телепортом")
                translation(MinecraftLocales.EN_US, "Wait a little before teleporting again!")
            }
        ),
        @SerialName("found_place")
        val foundPlace: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Место нашлось!")
                translation(MinecraftLocales.EN_US, "Found a place for you!")
            }
        ),
        @SerialName("not_found_place")
        val notFoundPlace: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Место не нашлось")
                translation(MinecraftLocales.EN_US, "Could not find a place!")
            }
        ),
        @SerialName("max_rtp_retries")
        val maxRetries: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Безопасное место не нашлось, попробуйте ещё раз")
                translation(MinecraftLocales.EN_US, "Could not find a safe place, try again")
            }
        ),
        @SerialName("searching")
        val searching: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Ищем для вас место...")
                translation(MinecraftLocales.EN_US, "Looking for a place for you...")
            }
        ),
        @SerialName("low_tick_time")
        internal val lowTickTime: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Сервер сейчас перегружен (TPS %tps%), попробуйте позже")
                translation(MinecraftLocales.EN_US, "The server is lagging (TPS %tps%), try again later")
            }
        ),
        @SerialName("did_you_mean_tpr")
        val didYouMeanTpr: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Возможно, вы хотели ввести /tpr")
                translation(MinecraftLocales.EN_US, "&#db2c18Did you mean /tpr?")
            }
        ),
    )

    @Serializable
    data class Tpa(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BTPA&7] "),
        @SerialName("you_have_no_pending_tp")
        val youHaveNoPendingTp: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Вы никому не отправляли запрос")
                translation(MinecraftLocales.EN_US, "You have not sent any request")
            }
        ),
        @SerialName("request_cancelled")
        val requestCancelled: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Запрос отменён")
                translation(MinecraftLocales.EN_US, "Request cancelled")
            }
        ),
        @SerialName("no_pending_tp_to_deny")
        val noPendingTpToDeny: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Запросов к вам нет")
                translation(MinecraftLocales.EN_US, "Nobody sent you a request")
            }
        ),
        @SerialName("cant_tp_self")
        val cantTpSelf: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Нельзя отправить запрос самому себе")
                translation(MinecraftLocales.EN_US, "You cannot send a request to yourself")
            }
        ),
        @SerialName("request_sent")
        val requestSent: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Запрос отправлен")
                translation(MinecraftLocales.EN_US, "Request sent")
            }
        ),
        @SerialName("request_accepted")
        val requestAccepted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Запрос принят")
                translation(MinecraftLocales.EN_US, "Request accepted")
            }
        ),
        @SerialName("request_denied")
        internal val requestDenied: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Игрок %player% отклоняет ваш запрос")
                translation(MinecraftLocales.EN_US, "%player% denied your request")
            }
        ),
        @SerialName("request_tpa")
        internal val requestTpa: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Игрок %player% хочет телепортироваться к вам")
                translation(MinecraftLocales.EN_US, "%player% wants to teleport to you")
            }
        ),
        @SerialName("request_tpa_here")
        internal val requestTpaHere: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Игрок %player% хочет телепортировать вас к себе")
                translation(MinecraftLocales.EN_US, "%player% wants to teleport you to them")
            }
        ),
    )

    @Serializable
    data class Homes(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BДОМ&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BHOMES&7] ")
        },
        @SerialName("homeCreated")
        val created: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Дом создан!")
                translation(MinecraftLocales.EN_US, "Home created!")
            }
        ),
        @SerialName("homeOverridden")
        val overwritten: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Дом перенесён сюда!")
                translation(MinecraftLocales.EN_US, "Home moved here!")
            }
        ),
        @SerialName("homeAlreadyExists")
        val alreadyExists: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "Дом с таким именем уже есть. Чтобы перенести его сюда, добавьте в конец команды force"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "A home with this name already exists! To move it here, add force to the end of the command"
                )
            }
        ),
        @SerialName("homeLimitReached")
        internal val limitReached: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Больше домов нельзя, ваш предел: %limit%")
                translation(MinecraftLocales.EN_US, "You have reached the home limit: %limit%")
            }
        ),
        @SerialName("homeNotFound")
        val notFound: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Такого дома нет!")
                translation(MinecraftLocales.EN_US, "Home not found!")
            }
        ),
        @SerialName("homeDeleted")
        val deleted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Дом удалён!")
                translation(MinecraftLocales.EN_US, "Home deleted!")
            }
        ),
        @SerialName("teleporting")
        val teleported: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Вы дома")
                translation(MinecraftLocales.EN_US, "You are home")
            }
        ),
    )

    @Serializable
    data class Jails(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BТЮРЬМА&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BJAIL&7] ")
        },
        @SerialName("jailsList")
        internal val list: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Тюрьмы: %jails%")
                translation(MinecraftLocales.EN_US, "Jails: %jails%")
            }
        ),
        @SerialName("jailCreatedSuccess")
        internal val created: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Тюрьма создана: %jail%")
                translation(MinecraftLocales.EN_US, "Jail created: %jail%")
            }
        ),
        @SerialName("jailCreatedFail")
        val creationFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Не удалось создать тюрьму, причина в консоли")
                translation(MinecraftLocales.EN_US, "Could not create the jail, see the console")
            }
        ),
        @SerialName("jailDeleteSuccess")
        internal val deleted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Тюрьма удалена: %jail%")
                translation(MinecraftLocales.EN_US, "Jail deleted: %jail%")
            }
        ),
        @SerialName("jailDeleteFail")
        val deletionFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Не удалось удалить тюрьму, причина в консоли")
                translation(MinecraftLocales.EN_US, "Could not delete the jail, see the console")
            }
        ),
        @SerialName("inmateAddSuccess")
        internal val inmateJailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Игрок %name% посажен в тюрьму %jail%")
                translation(MinecraftLocales.EN_US, "%name% is now in jail %jail%")
            }
        ),
        @SerialName("inmateAddFail")
        val jailingFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Не удалось посадить в тюрьму, причина в консоли")
                translation(MinecraftLocales.EN_US, "Could not jail the player, see the console")
            }
        ),
        @SerialName("inmateFreeSuccess")
        internal val inmateReleased: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Игрок %name% на свободе")
                translation(MinecraftLocales.EN_US, "%name% is free")
            }
        ),
        @SerialName("inmateFreeFail")
        val releaseFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Не удалось выпустить из тюрьмы, причина в консоли")
                translation(MinecraftLocales.EN_US, "Could not release the player from jail, see the console")
            }
        ),
        @SerialName("jailHasInmates")
        internal val hasInmates: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "В тюрьме %jail% ещё сидят игроки!")
                translation(MinecraftLocales.EN_US, "Jail %jail% still has inmates!")
            }
        ),
        @SerialName("youVeBeenFreed")
        val released: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Вас выпустили из тюрьмы!")
                translation(MinecraftLocales.EN_US, "You are out of jail!")
            }
        ),
        @SerialName("youVeBeenJailed")
        internal val jailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Вас посадили в тюрьму на %time%!")
                translation(MinecraftLocales.EN_US, "You are in jail for %time%!")
            }
        ),
        @SerialName("youInJail")
        val inJail: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Вы в тюрьме за нарушение. Команды здесь не работают")
                translation(MinecraftLocales.EN_US, "You are in jail for breaking a rule. Commands don't work here")
            }
        ),
        @SerialName("jailedCommandBlocked")
        val commandBlocked: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "В тюрьме команды не работают")
                translation(MinecraftLocales.EN_US, "Commands don't work in jail")
            }
        ),
    )

    @Serializable
    data class Economy(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BДЕНЬГИ&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BECO&7] ")
        },
        @SerialName("errorTransferMoney")
        val transferFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Не удалось выдать деньги")
                translation(MinecraftLocales.EN_US, "&#db2c18Could not give the money")
            }
        ),
        @SerialName("moneyTransferred")
        val transferred: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Деньги выданы игроку")
                translation(MinecraftLocales.EN_US, "&#42f596Gave the money to the player")
            }
        ),
        @SerialName("playerBalance")
        internal val balance: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Баланс игрока: %balance%")
                translation(MinecraftLocales.EN_US, "&#42f596Player balance: %balance%")
            }
        ),
        @SerialName("currencies")
        internal val currencies: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Валюты: %currencies%")
                translation(MinecraftLocales.EN_US, "&#42f596Currencies: %currencies%")
            }
        ),
        @SerialName("topsTitle")
        val topTitle: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Топ игроков по балансу:")
                translation(MinecraftLocales.EN_US, "&#42f596Top players by balance:")
            }
        ),
        @SerialName("topsEmpty")
        val topEmpty: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596В топе пока никого")
                translation(MinecraftLocales.EN_US, "&#42f596Nobody is in the top yet")
            }
        ),
        @SerialName("topItem")
        internal val topItem: LocalizedText = prefix.concat(
            LocalizedText.shared("&#42f596%index%. %name% → %balance%")
        ),
        @SerialName("currency_not_found")
        val currencyNotFound: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Валюта не найдена!")
                translation(MinecraftLocales.EN_US, "&#db2c18Currency not found!")
            }
        ),
    )

    @Serializable
    data class Menu(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BAspeKt&7] "),
        @SerialName("not_found")
        val notFound: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Меню с таким ID нет")
                translation(MinecraftLocales.EN_US, "&#db2c18There is no menu with this ID")
            }
        ),
        @SerialName("not_enough_money")
        val notEnoughMoney: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Не хватает денег!")
                translation(MinecraftLocales.EN_US, "&#db2c18Not enough money!")
            }
        ),
    )

    @Serializable
    data class ChatGame(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BКВИЗ&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BQUIZ&7] ")
        },
        @SerialName("solve_riddle")
        internal val solveRiddle: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Загадка: %quiz% → &2/quiz ОТВЕТ")
                translation(MinecraftLocales.EN_US, "Riddle: %quiz% → &2/quiz ANSWER")
            }
        ),
        @SerialName("solve_example")
        internal val solveExample: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Пример: %quiz% → &2/quiz ОТВЕТ")
                translation(MinecraftLocales.EN_US, "Solve: %quiz% → &2/quiz ANSWER")
            }
        ),
        @SerialName("solve_anagram")
        internal val solveAnagram: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Анаграмма: %quiz% → &2/quiz ОТВЕТ")
                translation(MinecraftLocales.EN_US, "Anagram: %quiz% → &2/quiz ANSWER")
            }
        ),
        @SerialName("solve_quadratic")
        internal val solveQuadratic: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "Квадратное уравнение: %quiz% → &2/quiz ОТВЕТ &7Подойдёт любой корень с точностью до сотой, например 0.02, 0.3 или 1.0"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "Quadratic equation: %quiz% → &2/quiz ANSWER &7Any root will do, rounded to hundredths, for example 0.02, 0.3 or 1.0"
                )
            }
        ),
        @SerialName("no_quiz_available")
        val noQuizAvailable: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Сейчас вопросов нет")
                translation(MinecraftLocales.EN_US, "&#db2c18There is no quiz right now")
            }
        ),
        @SerialName("wrong_answer")
        val wrongAnswer: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Неверно!")
                translation(MinecraftLocales.EN_US, "&#db2c18Wrong answer!")
            }
        ),
        @SerialName("reward_not_paid")
        val rewardNotPaid: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#db2c18Ответ верный, но награду не удалось выплатить. Сообщите администратору."
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&#db2c18Your answer is right, but the reward did not go through. Tell an admin."
                )
            }
        ),
        @SerialName("game_ended")
        internal val moneyRewarded: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&6%player% &7знает ответ и получает &6%amount% &7монет!")
                translation(MinecraftLocales.EN_US, "&6%player% &7knows the answer and gets &6%amount% &7coins!")
            }
        ),
    )

    @Serializable
    data class MoneyAdvancement(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BДОСТИЖЕНИЕ&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BADVANCEMENT&7] ")
        },
        @SerialName("challenge_completed")
        internal val challengeCompleted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Вы выполнили испытание. Награда: %money% монет")
                translation(MinecraftLocales.EN_US, "You completed a challenge. Reward: %money% coins")
            }
        ),
        @SerialName("goal_completed")
        internal val goalCompleted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Вы достигли цели. Награда: %money% монет")
                translation(MinecraftLocales.EN_US, "You reached a goal. Reward: %money% coins")
            }
        ),
        @SerialName("task_completed")
        internal val taskCompleted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Вы получили достижение. Награда: %money% монет")
                translation(MinecraftLocales.EN_US, "You got an advancement. Reward: %money% coins")
            }
        ),
    )

    @Serializable
    data class MoneyDrop(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BAspeKt&7] "),
        @SerialName("item_name")
        val itemName: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&6Монетка")
            translation(MinecraftLocales.EN_US, "&6Coin")
        },
        @SerialName("picked_up")
        internal val pickedUp: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Подобрано загадочных монет: {AMOUNT}")
                translation(MinecraftLocales.EN_US, "&#42f596You picked up {AMOUNT} mysterious coins")
            }
        ),
    )

    @Serializable
    data class Claim(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BПРИВАТ&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BCLAIM&7] ")
        },
        @SerialName("flag_changed")
        val flagChanged: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Флаг чанка изменён")
                translation(MinecraftLocales.EN_US, "Chunk flag changed!")
            }
        ),
        @SerialName("claimed")
        val claimed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Чанк теперь ваш")
                translation(MinecraftLocales.EN_US, "You claimed the chunk!")
            }
        ),
        @SerialName("unclaimed")
        val unclaimed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Чанк снова ничей")
                translation(MinecraftLocales.EN_US, "The chunk is free!")
            }
        ),
        @SerialName("error")
        val error: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Не получилось, причина в консоли")
                translation(MinecraftLocales.EN_US, "That did not work, see the console")
            }
        ),
        @SerialName("map")
        val mapTitle: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Карта чанков:")
                translation(MinecraftLocales.EN_US, "Chunk map:")
            }
        ),
        @SerialName("member_added")
        val memberAdded: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Участник добавлен")
                translation(MinecraftLocales.EN_US, "Member added")
            }
        ),
        @SerialName("member_removed")
        val memberRemoved: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Участник удалён")
                translation(MinecraftLocales.EN_US, "Member removed")
            }
        ),
        @SerialName("action_blocked")
        internal val actionBlocked: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "В этом чанке запрещено: %action%")
                translation(MinecraftLocales.EN_US, "Not allowed in this chunk: %action%")
            }
        ),
        @SerialName("chunk_under_claim")
        val alreadyClaimed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Этот чанк уже занят")
                translation(MinecraftLocales.EN_US, "This chunk is already claimed!")
            }
        ),
        @SerialName("no_claim_here")
        val noneHere: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Здесь нет привата")
                translation(MinecraftLocales.EN_US, "There is no claim here!")
            }
        ),
        @SerialName("not_claim_owner")
        val notOwner: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Это не ваш приват")
                translation(MinecraftLocales.EN_US, "You are not the owner of this claim!")
            }
        ),
        @SerialName("already_member")
        val alreadyMember: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Игрок уже в этом привате")
                translation(MinecraftLocales.EN_US, "The player is already a member of the claim!")
            }
        ),
        @SerialName("not_member")
        val notMember: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Игрока нет в этом привате")
                translation(MinecraftLocales.EN_US, "The player is not a member of the claim!")
            }
        ),
    )

    @Serializable
    data class Sit(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BСИДЕТЬ&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BSIT&7] ")
        },
        @SerialName("already")
        val already: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Вы уже сидите")
                translation(MinecraftLocales.EN_US, "&#dbbb18You are already sitting")
            }
        ),
        @SerialName("air")
        val inAir: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Нельзя сидеть в воздухе")
                translation(MinecraftLocales.EN_US, "&#dbbb18You cannot sit in the air")
            }
        ),
        @SerialName("too_far")
        val tooFar: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Слишком далеко")
                translation(MinecraftLocales.EN_US, "&#dbbb18Too far away")
            }
        ),
        @SerialName("cant_sit_in_block")
        val insideBlock: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Нельзя сидеть в блоке")
                translation(MinecraftLocales.EN_US, "&#dbbb18You cannot sit inside a block")
            }
        )
    )

    @Serializable
    data class NewBee(
        @SerialName("welcome_prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BНОВИЧОК&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BNEWCOMER&7] ")
        },
        @SerialName("welcome_back_permissions")
        internal val welcomeBack: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#1D72F2Вы новичок! &6Первые %duration% игры после смерти можно вернуться на место гибели командой /back"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&#1D72F2You are a newcomer! &6For your first %duration% of play you can return to where you died with /back"
                )
            }
        ),
        @SerialName("welcome_other_permissions")
        internal val welcomeOther: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#1D72F2Вы новичок! &6Первые %duration% игры у вас есть дополнительные права"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&#1D72F2You are a newcomer! &6For your first %duration% of play you have extra permissions"
                )
            }
        ),
        @SerialName("duration_minutes")
        internal val minutes: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%minutes% мин")
            translation(MinecraftLocales.EN_US, "%minutes% min")
        },
        @SerialName("duration_minutes_seconds")
        internal val minutesAndSeconds: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "%minutes% мин %seconds% сек")
            translation(MinecraftLocales.EN_US, "%minutes% min %seconds% sec")
        },
    )

    @Serializable
    data class Swear(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BФИЛЬТР&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BFILTER&7] ")
        },
        @SerialName("swearFilterEnabled")
        val enabled: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Фильтр мата включён")
                translation(MinecraftLocales.EN_US, "Swear filter enabled")
            }
        ),
        @SerialName("swearFilterDisabled")
        val disabled: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Фильтр мата выключен")
                translation(MinecraftLocales.EN_US, "Swear filter disabled")
            }
        ),
        @SerialName("swearFilterEnabledFor")
        internal val enabledFor: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Фильтр мата включён для {player}")
                translation(MinecraftLocales.EN_US, "Swear filter enabled for {player}")
            }
        ),
        @SerialName("swearFilterDisabledFor")
        internal val disabledFor: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "Фильтр мата выключен для {player}")
                translation(MinecraftLocales.EN_US, "Swear filter disabled for {player}")
            }
        ),
    )

    @Serializable
    data class Duel(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BДУЭЛЬ&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BDUEL&7] ")
        },
        @SerialName("queued")
        internal val queued: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Вы в очереди на дуэль. Место: &6%position%")
                translation(MinecraftLocales.EN_US, "&#42f596You are in the duel queue. Position: &6%position%")
            }
        ),
        @SerialName("already_queued")
        val alreadyQueued: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Вы уже в очереди")
                translation(MinecraftLocales.EN_US, "&#dbbb18You are already in the queue")
            }
        ),
        @SerialName("already_fighting")
        val alreadyFighting: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Вы уже в дуэли")
                translation(MinecraftLocales.EN_US, "&#dbbb18You are already in a duel")
            }
        ),
        @SerialName("not_ready")
        val notReady: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Арена для дуэлей не готова")
                translation(MinecraftLocales.EN_US, "&#db2c18The duel arena is not ready")
            }
        ),
        @SerialName("queue_left")
        val queueLeft: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Вы вышли из очереди на дуэль")
                translation(MinecraftLocales.EN_US, "&#dbbb18You left the duel queue")
            }
        ),
        @SerialName("not_queued")
        val notQueued: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Вы не в очереди и не в дуэли")
                translation(MinecraftLocales.EN_US, "&#dbbb18You are neither in the queue nor in a duel")
            }
        ),
        @SerialName("queue_closed")
        val queueClosed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Дуэли закрыты, очередь очищена")
                translation(MinecraftLocales.EN_US, "&#db2c18Duels are closed, the queue is cleared")
            }
        ),
        @SerialName("refused_dead")
        val refusedDead: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Мёртвые не могут выйти на дуэль")
                translation(MinecraftLocales.EN_US, "&#db2c18You cannot join a duel while dead")
            }
        ),
        @SerialName("refused_sleeping")
        val refusedSleeping: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Нельзя выйти на дуэль во сне")
                translation(MinecraftLocales.EN_US, "&#db2c18You cannot join a duel while sleeping")
            }
        ),
        @SerialName("refused_game_mode")
        val refusedGameMode: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Дуэли только для режима выживания")
                translation(MinecraftLocales.EN_US, "&#db2c18Duels are for survival mode only")
            }
        ),
        @SerialName("refused_flight")
        val refusedFlight: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Выключите полёт, чтобы выйти на дуэль")
                translation(MinecraftLocales.EN_US, "&#db2c18Turn flight off to join a duel")
            }
        ),
        @SerialName("refused_god_mode")
        val refusedGodMode: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Выключите неуязвимость, чтобы выйти на дуэль")
                translation(MinecraftLocales.EN_US, "&#db2c18Turn god mode off to join a duel")
            }
        ),
        @SerialName("refused_ticket")
        val refusedTicket: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Данные прошлой дуэли повреждены, сообщите админу")
                translation(MinecraftLocales.EN_US, "&#db2c18Your last duel has broken data, tell an admin")
            }
        ),
        @SerialName("start_failed")
        val startFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Не удалось начать дуэль")
                translation(MinecraftLocales.EN_US, "&#db2c18The duel could not start")
            }
        ),
        @SerialName("countdown")
        internal val countdown: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Дуэль с &6%player% &#dbbb18начнётся через &6%seconds%")
                translation(MinecraftLocales.EN_US, "&#dbbb18The duel with &6%player% &#dbbb18starts in &6%seconds%")
            }
        ),
        @SerialName("started")
        val started: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Бой!")
                translation(MinecraftLocales.EN_US, "&#42f596Fight!")
            }
        ),
        @SerialName("victory")
        internal val victory: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Вы победили в дуэли с &6%player%")
                translation(MinecraftLocales.EN_US, "&#42f596You won the duel against &6%player%")
            }
        ),
        @SerialName("defeat")
        internal val defeat: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Вы проиграли дуэль с &6%player%")
                translation(MinecraftLocales.EN_US, "&#db2c18You lost the duel to &6%player%")
            }
        ),
        @SerialName("draw")
        val draw: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Время вышло, ничья")
                translation(MinecraftLocales.EN_US, "&#dbbb18Time is up, the duel is a draw")
            }
        ),
        @SerialName("no_result")
        val noResult: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Дуэль закрыта без результата")
                translation(MinecraftLocales.EN_US, "&#dbbb18The duel ended without a result")
            }
        ),
        @SerialName("command_blocked")
        val commandBlocked: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18В дуэли команды недоступны. Сдаться: &6/duel leave")
                translation(MinecraftLocales.EN_US, "&#db2c18Commands are blocked in a duel. Give up: &6/duel leave")
            }
        ),
        @SerialName("point_saved")
        internal val pointSaved: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Точка &6%point% &#42f596сохранена")
                translation(MinecraftLocales.EN_US, "&#42f596Point &6%point% &#42f596is saved")
            }
        ),
        @SerialName("point_not_saved")
        val pointNotSaved: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Точка не сохранена, причина в логе сервера")
                translation(MinecraftLocales.EN_US, "&#db2c18The point is not saved, see the server log")
            }
        ),
        @SerialName("configuration_unreadable")
        val configurationUnreadable: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18В duel.yml ошибка, исправьте её и перезагрузите плагин")
                translation(MinecraftLocales.EN_US, "&#db2c18duel.yml has an error, fix it and reload the plugin")
            }
        ),
        @SerialName("arena_ready")
        val arenaReady: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Арена готова")
                translation(MinecraftLocales.EN_US, "&#42f596The arena is ready")
            }
        ),
        @SerialName("arena_point_missing")
        val arenaPointMissing: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Задайте все точки: pos1, pos2, start1, start2, exit")
                translation(MinecraftLocales.EN_US, "&#dbbb18Set all points: pos1, pos2, start1, start2, exit")
            }
        ),
        @SerialName("arena_different_worlds")
        val arenaDifferentWorlds: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Углы и точки старта должны быть в одном мире")
                translation(MinecraftLocales.EN_US, "&#dbbb18Corners and starts must be in the same world")
            }
        ),
        @SerialName("arena_too_low")
        internal val arenaTooLow: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Арена ниже %blocks% блоков, поднимите pos1 или pos2")
                translation(
                    MinecraftLocales.EN_US,
                    "&#dbbb18The arena is lower than %blocks% blocks, raise pos1 or pos2"
                )
            }
        ),
        @SerialName("arena_start_outside")
        val arenaStartOutside: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18start1 и start2 должны быть внутри арены")
                translation(MinecraftLocales.EN_US, "&#dbbb18start1 and start2 must be inside the arena")
            }
        ),
        @SerialName("arena_exit_inside")
        val arenaExitInside: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18exit должен быть вне арены")
                translation(MinecraftLocales.EN_US, "&#dbbb18exit must be outside the arena")
            }
        ),
    )

    @Serializable
    data class Street(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BУЧАСТОК&7] ")
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BPLOT&7] ")
        },
        @SerialName("claimed")
        val claimed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596Участок ваш")
                translation(MinecraftLocales.EN_US, "&#42f596The plot is yours")
            }
        ),
        @SerialName("not_plot")
        val notPlot: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Здесь нет участка: это дорога или земля вне улицы")
                translation(
                    MinecraftLocales.EN_US,
                    "&#db2c18There is no plot here: this is a road or land outside the street"
                )
            }
        ),
        @SerialName("other_town")
        val otherTown: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Это участок другого города")
                translation(MinecraftLocales.EN_US, "&#db2c18This plot belongs to another town")
            }
        ),
        @SerialName("occupied")
        val occupied: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Этот участок уже занят")
                translation(MinecraftLocales.EN_US, "&#db2c18This plot is already taken")
            }
        ),
        @SerialName("already_has_plot")
        val alreadyHasPlot: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18У вас уже есть участок, на игрока только один")
                translation(MinecraftLocales.EN_US, "&#db2c18You already have a plot, only one per player")
            }
        ),
        @SerialName("unavailable")
        val unavailable: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18Улица сейчас недоступна, попробуйте позже")
                translation(MinecraftLocales.EN_US, "&#dbbb18The street is unavailable right now, try again later")
            }
        ),
        @SerialName("npc_placed")
        val npcPlaced: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596НПС поставлен")
                translation(MinecraftLocales.EN_US, "&#42f596NPC placed")
            }
        ),
        @SerialName("npc_moved")
        val npcMoved: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596НПС перенесён сюда")
                translation(MinecraftLocales.EN_US, "&#42f596NPC moved here")
            }
        ),
        @SerialName("npc_removed")
        val npcRemoved: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#42f596НПС убран")
                translation(MinecraftLocales.EN_US, "&#42f596NPC removed")
            }
        ),
        @SerialName("npc_missing")
        val npcMissing: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18У вас нет такого НПС")
                translation(MinecraftLocales.EN_US, "&#dbbb18You do not have this NPC")
            }
        ),
        @SerialName("not_own_plot")
        val notOwnPlot: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18НПС можно ставить только на своём участке")
                translation(MinecraftLocales.EN_US, "&#db2c18You can only place NPCs on your own plot")
            }
        ),
        @SerialName("npcs_loading")
        val npcsLoading: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#dbbb18НПС ещё загружаются, попробуйте через минуту")
                translation(MinecraftLocales.EN_US, "&#dbbb18NPCs are still loading, try again in a minute")
            }
        ),
        @SerialName("unsafe_name")
        val unsafeName: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.RU_RU,
                    "&#db2c18Ваш ник нельзя подставить в команду НПС: разрешены только латиница, цифры и _ . -"
                )
                translation(
                    MinecraftLocales.EN_US,
                    "&#db2c18Your nickname cannot be used in an NPC command: only A-Z, 0-9 and _ . - are allowed"
                )
            }
        ),
        @SerialName("npc_failed")
        val npcFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.RU_RU, "&#db2c18Не получилось изменить НПС, сообщите администрации")
                translation(MinecraftLocales.EN_US, "&#db2c18Could not change the NPC, tell an admin")
            }
        )
    )
}
