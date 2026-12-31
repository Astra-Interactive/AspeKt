@file:Suppress("MaxLineLength", "MaximumLineLength", "LongParameterList", "FileLength")

package ru.astrainteractive.aspekt.core.plugin.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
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
        val noPermission: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18You don't have permission!")
                translation(MinecraftLocales.RU_RU, "&#db2c18У вас нет прав!")
            }
        ),
        @SerialName("wrong_usage")
        val wrongUsage: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Wrong usage!")
                translation(MinecraftLocales.RU_RU, "&#db2c18Неверное использование!")
            }
        ),
        @SerialName("only_player_command")
        val onlyPlayerCommand: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18This command is for players only!")
                translation(MinecraftLocales.RU_RU, "&#db2c18Эта команда только для игроков!")
            }
        ),
        @SerialName("player_not_found")
        val playerNotFound: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Player not found!")
                translation(MinecraftLocales.RU_RU, "&#db2c18Игрок не найден!")
            }
        ),
        @SerialName("invalid_argument")
        val invalidArgument: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Invalid argument value!")
                translation(MinecraftLocales.RU_RU, "&#db2c18Неверное значение аргумента!")
            }
        ),
        @SerialName("unknown_error")
        val unknownError: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18The command failed with an unknown error")
                translation(MinecraftLocales.RU_RU, "&#db2c18Команда завершилась с неизвестной ошибкой")
            }
        ),
    )

    @Serializable
    data class Reload(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BAspeKt&7] "),
        @SerialName("started")
        val started: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18Reloading the plugin")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Перезагрузка плагина")
            }
        ),
        @SerialName("completed")
        val completed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596Reload complete")
                translation(MinecraftLocales.RU_RU, "&#42f596Перезагрузка успешно завершена")
            }
        ),
    )

    @Serializable
    data class Gathering(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.EN_US, "&7[&#DBB72BEVENT&7] ")
            translation(MinecraftLocales.RU_RU, "&7[&#DBB72BСОБЫТИЕ&7] ")
        },
        @SerialName("approaching")
        internal val approaching: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&6«%name%» &#1D72F2starts in &6%time%")
                translation(MinecraftLocales.RU_RU, "&6«%name%» &#1D72F2начнётся через &6%time%")
            }
        ),
        @SerialName("started")
        internal val started: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&6«%name%» &#42f596has started! It ends in &6%time%")
                translation(MinecraftLocales.RU_RU, "&6«%name%» &#42f596начинается! До конца &6%time%")
            }
        ),
        @SerialName("ended")
        internal val ended: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&6«%name%» &#dbbb18is over")
                translation(MinecraftLocales.RU_RU, "&6«%name%» &#dbbb18заканчивается")
            }
        ),
        @SerialName("status_running")
        internal val statusRunning: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596Now: &6«%name%»&#42f596, &6%time% &#42f596left")
                translation(MinecraftLocales.RU_RU, "&#42f596Сейчас идёт &6«%name%»&#42f596, осталось &6%time%")
            }
        ),
        @SerialName("status_idle")
        val statusIdle: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&7No event is running")
                translation(MinecraftLocales.RU_RU, "&7Сейчас событий нет")
            }
        ),
        @SerialName("status_next")
        internal val statusNext: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#1D72F2Next: &6«%name%»&#1D72F2, &6%start% &7(%zone%)&#1D72F2, in &6%time%"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#1D72F2Следующее: &6«%name%»&#1D72F2, &6%start% &7(%zone%)&#1D72F2, через &6%time%"
                )
            }
        ),
        @SerialName("status_nothing_scheduled")
        val statusNothingScheduled: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&7No event is scheduled")
                translation(MinecraftLocales.RU_RU, "&7Событий по расписанию нет")
            }
        ),
        @SerialName("start_done")
        internal val startDone: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596You started &6«%name%»&#42f596, it ends in &6%time%")
                translation(MinecraftLocales.RU_RU, "&#42f596Вы запустили &6«%name%»&#42f596, до конца &6%time%")
            }
        ),
        @SerialName("scheduled_start_counted")
        internal val scheduledStartCounted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#dbbb18This counts as the scheduled start at &6%start%&#dbbb18, it will not start again"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#dbbb18Это засчитано как запуск по расписанию в &6%start%&#dbbb18, второго запуска не будет"
                )
            }
        ),
        @SerialName("replacement_planned")
        internal val replacementPlanned: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#dbbb18It ends early: &6«%name%» &#dbbb18starts by schedule at &6%start% &#dbbb18and takes its place"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#dbbb18Закончится раньше: в &6%start% &#dbbb18по расписанию начнётся &6«%name%» &#dbbb18и займёт его место"
                )
            }
        ),
        @SerialName("already_running")
        internal val alreadyRunning: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#db2c18The event &6%id% &#db2c18is running, stop it first: &6/gathering stop"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#db2c18Уже идёт событие &6%id%&#db2c18, сначала остановите его: &6/gathering stop"
                )
            }
        ),
        @SerialName("not_found")
        internal val notFound: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18There is no event &6%id%&#db2c18. Events: &6%ids%")
                translation(MinecraftLocales.RU_RU, "&#db2c18События &6%id% &#db2c18нет. Есть: &6%ids%")
            }
        ),
        @SerialName("overlapped")
        internal val overlapped: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&6«%name%» &#db2c18starts at &6%start%&#db2c18, give a shorter duration: &6/gathering start <id> 30m"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#db2c18В &6%start% &#db2c18начнётся &6«%name%»&#db2c18, укажите длительность короче: &6/gathering start <id> 30m"
                )
            }
        ),
        @SerialName("wrong_duration")
        internal val wrongDuration: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&6%duration% &#db2c18is not a duration. Write it like &630m&#db2c18, &61h30m &#db2c18or &62h&#db2c18, shorter than 7 days"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&6%duration% &#db2c18— неверная длительность. Пример: &630m&#db2c18, &61h30m &#db2c18или &62h&#db2c18, меньше 7 дней"
                )
            }
        ),
        @SerialName("stop_done")
        internal val stopDone: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596The event &6%id% &#42f596is stopped")
                translation(MinecraftLocales.RU_RU, "&#42f596Событие &6%id% &#42f596остановлено")
            }
        ),
        @SerialName("unavailable")
        val unavailable: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#db2c18Events are paused: their file could not be read or written, the reason is in the console"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#db2c18События приостановлены: их файл не удалось прочитать или записать, причина в консоли"
                )
            }
        ),
        @SerialName("time_days")
        internal val timeDays: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.EN_US, "%count%d")
            translation(MinecraftLocales.RU_RU, "%count% д")
        },
        @SerialName("time_hours")
        internal val timeHours: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.EN_US, "%count%h")
            translation(MinecraftLocales.RU_RU, "%count% ч")
        },
        @SerialName("time_minutes")
        internal val timeMinutes: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.EN_US, "%count%m")
            translation(MinecraftLocales.RU_RU, "%count% мин")
        },
        @SerialName("time_seconds")
        internal val timeSeconds: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.EN_US, "%count%s")
            translation(MinecraftLocales.RU_RU, "%count% с")
        },
    )

    @Serializable
    data class PlaytimeReward(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BНАГРАДА&7] "),
        @SerialName("rewarded")
        internal val rewarded: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#42f596You received &6%amount% &#42f596coins for the time spent on the server!"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#42f596Вы получили &6%amount% &#42f596монет за время, проведённое на сервере!"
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
                translation(MinecraftLocales.EN_US, "Too many teleports are running at once!")
                translation(MinecraftLocales.RU_RU, "Достигнуто максимальное количество одновременных телепортов!")
            }
        ),
        @SerialName("timeout")
        val timeout: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Wait a little before teleporting again!")
                translation(MinecraftLocales.RU_RU, "Подождите немного прежде чем телепортироваться!")
            }
        ),
        @SerialName("found_place")
        val foundPlace: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Found a place for you!")
                translation(MinecraftLocales.RU_RU, "Найдено место для вас!")
            }
        ),
        @SerialName("not_found_place")
        val notFoundPlace: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Could not find a place!")
                translation(MinecraftLocales.RU_RU, "Не удалось найти место!")
            }
        ),
        @SerialName("max_rtp_retries")
        val maxRetries: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "Could not find a safe place within the allowed number of attempts!"
                )
                translation(MinecraftLocales.RU_RU, "Не удалось найти безопасное место за отведённое число попыток!")
            }
        ),
        @SerialName("searching")
        val searching: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Looking for a place for you...")
                translation(MinecraftLocales.RU_RU, "Ищем для вас место...")
            }
        ),
        @SerialName("low_tick_time")
        internal val lowTickTime: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "TPS is too low: %tps%!")
                translation(MinecraftLocales.RU_RU, "Слишком маленький TPS: %tps%!")
            }
        ),
        @SerialName("did_you_mean_tpr")
        val didYouMeanTpr: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Maybe you meant /tpr")
                translation(MinecraftLocales.RU_RU, "&#db2c18Возможно, вы хотели ввести /tpr")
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
                translation(MinecraftLocales.EN_US, "You are not waiting to teleport to anyone")
                translation(MinecraftLocales.RU_RU, "Вы не ожидаете телепортации к игроку")
            }
        ),
        @SerialName("request_cancelled")
        val requestCancelled: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Request cancelled")
                translation(MinecraftLocales.RU_RU, "Запрос отменен")
            }
        ),
        @SerialName("no_pending_tp_to_deny")
        val noPendingTpToDeny: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You have no active requests")
                translation(MinecraftLocales.RU_RU, "У вас нет активных запросов")
            }
        ),
        @SerialName("cant_tp_self")
        val cantTpSelf: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You cannot send a request to yourself")
                translation(MinecraftLocales.RU_RU, "Нельзя отправить запрос самому себе")
            }
        ),
        @SerialName("request_sent")
        val requestSent: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Request sent")
                translation(MinecraftLocales.RU_RU, "Запрос отправлен")
            }
        ),
        @SerialName("request_accepted")
        val requestAccepted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Request accepted")
                translation(MinecraftLocales.RU_RU, "Запрос принят")
            }
        ),
        @SerialName("request_denied")
        internal val requestDenied: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "%player% denied the request")
                translation(MinecraftLocales.RU_RU, "Игрок %player% отменил запрос")
            }
        ),
        @SerialName("request_tpa")
        internal val requestTpa: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "%player% wants to teleport you to them")
                translation(MinecraftLocales.RU_RU, "Игрок %player% хочет телепортировать вас к себе")
            }
        ),
        @SerialName("request_tpa_here")
        internal val requestTpaHere: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "%player% wants to teleport to you")
                translation(MinecraftLocales.RU_RU, "Игрок %player% хочет к вам телепортироваться")
            }
        ),
    )

    @Serializable
    data class Homes(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BHOMES&7] "),
        @SerialName("homeCreated")
        val created: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Home created!")
                translation(MinecraftLocales.RU_RU, "Дом создан!")
            }
        ),
        @SerialName("homeOverridden")
        val overwritten: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Home overwritten!")
                translation(MinecraftLocales.RU_RU, "Дом перезаписан!")
            }
        ),
        @SerialName("homeAlreadyExists")
        val alreadyExists: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "A home with this name already exists! Add force to the end of the command to overwrite it"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "Дом с таким именем уже существует! Добавьте force в конец команды, чтобы перезаписать его"
                )
            }
        ),
        @SerialName("homeLimitReached")
        internal val limitReached: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You have reached the home limit: %limit%")
                translation(MinecraftLocales.RU_RU, "Вы достигли лимита домов: %limit%")
            }
        ),
        @SerialName("homeNotFound")
        val notFound: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Home not found!")
                translation(MinecraftLocales.RU_RU, "Такой дом не найден!")
            }
        ),
        @SerialName("homeDeleted")
        val deleted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Home deleted!")
                translation(MinecraftLocales.RU_RU, "Дом удален!")
            }
        ),
        @SerialName("teleporting")
        val teleported: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You have been teleported home")
                translation(MinecraftLocales.RU_RU, "Вы были телепортированы домой")
            }
        ),
    )

    @Serializable
    data class Jails(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BJAIL&7] "),
        @SerialName("jailsList")
        internal val list: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Jails: %jails%")
                translation(MinecraftLocales.RU_RU, "Список: %jails%")
            }
        ),
        @SerialName("jailCreatedSuccess")
        internal val created: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Jail created: %jail%")
                translation(MinecraftLocales.RU_RU, "Тюрьма создана: %jail%")
            }
        ),
        @SerialName("jailCreatedFail")
        val creationFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Could not create the jail. See the console for details.")
                translation(MinecraftLocales.RU_RU, "Не удалось создать тюрьму. Смотрите консоль для подробностей.")
            }
        ),
        @SerialName("jailDeleteSuccess")
        internal val deleted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Jail deleted: %jail%")
                translation(MinecraftLocales.RU_RU, "Тюрьма удалена: %jail%")
            }
        ),
        @SerialName("jailDeleteFail")
        val deletionFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Could not delete the jail. See the console for details.")
                translation(MinecraftLocales.RU_RU, "Не удалось удалить тюрьму. Смотрите консоль для подробностей.")
            }
        ),
        @SerialName("inmateAddSuccess")
        internal val inmateJailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "%name% has been jailed in %jail%")
                translation(MinecraftLocales.RU_RU, "Заключенный %name% посажен в %jail%")
            }
        ),
        @SerialName("inmateAddFail")
        val jailingFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Could not jail the player. See the console for details.")
                translation(MinecraftLocales.RU_RU, "Не удалось посадить в тюрьму. Смотрите консоль для подробностей.")
            }
        ),
        @SerialName("inmateFreeSuccess")
        internal val inmateReleased: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "%name% has been released")
                translation(MinecraftLocales.RU_RU, "Заключенный %name% освобожден")
            }
        ),
        @SerialName("inmateFreeFail")
        val releaseFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "Could not release the player from jail. See the console for details."
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "Не удалось освободить из тюрьмы. Смотрите консоль для подробностей."
                )
            }
        ),
        @SerialName("jailHasInmates")
        internal val hasInmates: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Jail %jail% still has inmates!")
                translation(MinecraftLocales.RU_RU, "Тюрьма %jail% содержит в себе заключенных!")
            }
        ),
        @SerialName("youVeBeenFreed")
        val released: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You have been released from jail!")
                translation(MinecraftLocales.RU_RU, "Вы были освобождены из тюрьмы!")
            }
        ),
        @SerialName("youVeBeenJailed")
        internal val jailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You have been jailed for %time%!")
                translation(MinecraftLocales.RU_RU, "Вы были посажены в тюрьму на %time%!")
            }
        ),
        @SerialName("youInJail")
        val inJail: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You broke a rule, so you are in jail! Commands are unavailable!")
                translation(
                    MinecraftLocales.RU_RU,
                    "Вы что-то нарушили, поэтому находитесь в тюрьме! Команды недоступны!"
                )
            }
        ),
        @SerialName("jailedCommandBlocked")
        val commandBlocked: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Commands are unavailable while you are in jail!")
                translation(MinecraftLocales.RU_RU, "Команды недоступны, пока вы находитесь в тюрьме!")
            }
        ),
    )

    @Serializable
    data class Economy(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BECO&7] "),
        @SerialName("errorTransferMoney")
        val transferFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Could not give the currency")
                translation(MinecraftLocales.RU_RU, "&#db2c18Не удалось выдать валюту")
            }
        ),
        @SerialName("moneyTransferred")
        val transferred: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596The currency was given to the player")
                translation(MinecraftLocales.RU_RU, "&#42f596Валюта успешно выдана игроку")
            }
        ),
        @SerialName("playerBalance")
        internal val balance: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596Player balance: %balance%")
                translation(MinecraftLocales.RU_RU, "&#42f596Баланс игрока %balance%")
            }
        ),
        @SerialName("currencies")
        internal val currencies: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596Available currencies: %currencies%")
                translation(MinecraftLocales.RU_RU, "&#42f596Доступные валюты: %currencies%")
            }
        ),
        @SerialName("topsTitle")
        val topTitle: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596Top players by balance:")
                translation(MinecraftLocales.RU_RU, "&#42f596Топ игроков по балансу:")
            }
        ),
        @SerialName("topsEmpty")
        val topEmpty: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596The top is empty!")
                translation(MinecraftLocales.RU_RU, "&#42f596Топ игроков пуст!")
            }
        ),
        @SerialName("topItem")
        internal val topItem: LocalizedText = prefix.concat(
            LocalizedText.shared("&#42f596%index%. %name% → %balance%")
        ),
        @SerialName("currency_not_found")
        val currencyNotFound: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Currency not found!")
                translation(MinecraftLocales.RU_RU, "&#db2c18Валюта не найдена!")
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
                translation(MinecraftLocales.EN_US, "&#db2c18No menu with this ID was found")
                translation(MinecraftLocales.RU_RU, "&#db2c18Меню с заданным ID не найдено")
            }
        ),
        @SerialName("not_enough_money")
        val notEnoughMoney: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Not enough money!")
                translation(MinecraftLocales.RU_RU, "&#db2c18Недостаточно средств!")
            }
        ),
    )

    @Serializable
    data class ChatGame(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BКВИЗ&7] "),
        @SerialName("solve_riddle")
        internal val solveRiddle: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Riddle: %quiz% → &2/quiz ANSWER")
                translation(MinecraftLocales.RU_RU, "Загадка: %quiz% → &2/quiz ОТВЕТ")
            }
        ),
        @SerialName("solve_example")
        internal val solveExample: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Solve: %quiz% → &2/quiz ANSWER")
                translation(MinecraftLocales.RU_RU, "Пример: %quiz% → &2/quiz ОТВЕТ")
            }
        ),
        @SerialName("solve_anagram")
        internal val solveAnagram: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Anagram: %quiz% → &2/quiz ANSWER")
                translation(MinecraftLocales.RU_RU, "Анаграмма: %quiz% → &2/quiz ОТВЕТ")
            }
        ),
        @SerialName("solve_quadratic")
        internal val solveQuadratic: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "Quadratic equation: %quiz% → &2/quiz ANSWER &7Any root, rounded to hundredths. For example: 0.02, 0.3, 1.0"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "Квадратное уравнение: %quiz% → &2/quiz ОТВЕТ &7Любой вариант ответа с точностью до сотой. Например: 0.02, 0.3, 1.0"
                )
            }
        ),
        @SerialName("no_quiz_available")
        val noQuizAvailable: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18There is no active quiz right now!")
                translation(MinecraftLocales.RU_RU, "&#db2c18В данный момент нет активного квиза!")
            }
        ),
        @SerialName("wrong_answer")
        val wrongAnswer: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Wrong answer!")
                translation(MinecraftLocales.RU_RU, "&#db2c18Ответ неверный!")
            }
        ),
        @SerialName("reward_not_paid")
        val rewardNotPaid: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#db2c18Your answer is right, but the reward could not be paid. Please tell an administrator."
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#db2c18Ответ верный, но награду не удалось выплатить. Сообщите администратору."
                )
            }
        ),
        @SerialName("game_ended")
        internal val moneyRewarded: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&6%player% &7guessed the right answer and received &6%amount% &7coins!"
                )
                translation(MinecraftLocales.RU_RU, "&6%player% &7угадал верный ответ! И получил &6%amount% &7монет!")
            }
        ),
    )

    @Serializable
    data class MoneyAdvancement(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BДОСТИЖЕНИЕ&7] "),
        @SerialName("challenge_completed")
        internal val challengeCompleted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You completed a challenge advancement and received %money% coins")
                translation(
                    MinecraftLocales.RU_RU,
                    "Вы выполнили достижение-челлендж и получили награду: %money% монет"
                )
            }
        ),
        @SerialName("goal_completed")
        internal val goalCompleted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You completed a goal advancement and received %money% coins")
                translation(MinecraftLocales.RU_RU, "Вы выполнили целевое достижение и получили награду: %money% монет")
            }
        ),
        @SerialName("task_completed")
        internal val taskCompleted: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You completed an advancement and received %money% coins")
                translation(MinecraftLocales.RU_RU, "Вы выполнили достижение и получили награду: %money% монет")
            }
        ),
    )

    @Serializable
    data class MoneyDrop(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BAspeKt&7] "),
        @SerialName("item_name")
        val itemName: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.EN_US, "&6Coin")
            translation(MinecraftLocales.RU_RU, "&6Монетка")
        },
        @SerialName("picked_up")
        internal val pickedUp: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596You picked up {AMOUNT} mysterious coins")
                translation(MinecraftLocales.RU_RU, "&#42f596Вы подобрали {AMOUNT} загадочных монет")
            }
        ),
    )

    @Serializable
    data class Claim(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BCLAIM&7] "),
        @SerialName("flag_changed")
        val flagChanged: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Chunk flag changed!")
                translation(MinecraftLocales.RU_RU, "Флаг чанка изменен!")
            }
        ),
        @SerialName("claimed")
        val claimed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You claimed the chunk!")
                translation(MinecraftLocales.RU_RU, "Вы заняли чанк!")
            }
        ),
        @SerialName("unclaimed")
        val unclaimed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "The chunk is free!")
                translation(MinecraftLocales.RU_RU, "Чанк свободен!")
            }
        ),
        @SerialName("error")
        val error: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Error! See the console")
                translation(MinecraftLocales.RU_RU, "Ошибка! Смотрите консоль")
            }
        ),
        @SerialName("map")
        val mapTitle: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Chunk map:")
                translation(MinecraftLocales.RU_RU, "Карта блоков:")
            }
        ),
        @SerialName("member_added")
        val memberAdded: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Member added")
                translation(MinecraftLocales.RU_RU, "Участник добавлен")
            }
        ),
        @SerialName("member_removed")
        val memberRemoved: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Member removed")
                translation(MinecraftLocales.RU_RU, "Участник удален")
            }
        ),
        @SerialName("action_blocked")
        internal val actionBlocked: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Error! %action% is blocked in this chunk!")
                translation(MinecraftLocales.RU_RU, "Ошибка! Действие %action% заблокировано на этом чанке!")
            }
        ),
        @SerialName("chunk_under_claim")
        val alreadyClaimed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "This chunk is already claimed!")
                translation(MinecraftLocales.RU_RU, "Этот чанк уже запривачен!")
            }
        ),
        @SerialName("no_claim_here")
        val noneHere: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "There is no claim here!")
                translation(MinecraftLocales.RU_RU, "На этом месте нет привата!")
            }
        ),
        @SerialName("not_claim_owner")
        val notOwner: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "You are not the owner of this claim!")
                translation(MinecraftLocales.RU_RU, "Вы не владелец привата!")
            }
        ),
        @SerialName("already_member")
        val alreadyMember: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "The player is already a member of the claim!")
                translation(MinecraftLocales.RU_RU, "Игрок уже участник привата!")
            }
        ),
        @SerialName("not_member")
        val notMember: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "The player is not a member of the claim!")
                translation(MinecraftLocales.RU_RU, "Игрок не участник привата!")
            }
        ),
    )

    @Serializable
    data class Sit(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BSIT&7] "),
        @SerialName("already")
        val already: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18You are already sitting")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Вы уже сидите")
            }
        ),
        @SerialName("air")
        val inAir: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18You cannot sit in the air")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Нельзя сидеть в воздухе")
            }
        ),
        @SerialName("too_far")
        val tooFar: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18Too far away")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Слишком далеко")
            }
        ),
        @SerialName("cant_sit_in_block")
        val insideBlock: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18You cannot sit inside a block")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Нельзя сидеть в блоке")
            }
        )
    )

    @Serializable
    data class NewBee(
        @SerialName("welcome_prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BНОВИЧОК&7] "),
        @SerialName("welcome_back_permissions")
        internal val welcomeBack: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#1D72F2You are a newcomer! &6For your first %duration% of play you can return to the place of your death with /back"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#1D72F2Вы новичок! &6Первые %duration% игры после смерти можно вернуться на место гибели командой /back"
                )
            }
        ),
        @SerialName("welcome_other_permissions")
        internal val welcomeOther: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#1D72F2You are a newcomer! &6For your first %duration% of play you have extra permissions"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#1D72F2Вы новичок! &6Первые %duration% игры у вас есть дополнительные права"
                )
            }
        ),
        @SerialName("duration_minutes")
        internal val minutes: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.EN_US, "%minutes% min")
            translation(MinecraftLocales.RU_RU, "%minutes% мин")
        },
        @SerialName("duration_minutes_seconds")
        internal val minutesAndSeconds: LocalizedText = LocalizedText.build {
            translation(MinecraftLocales.EN_US, "%minutes% min %seconds% sec")
            translation(MinecraftLocales.RU_RU, "%minutes% мин %seconds% сек")
        },
    )

    @Serializable
    data class Swear(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BSF&7] "),
        @SerialName("swearFilterEnabled")
        val enabled: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Swear filter enabled")
                translation(MinecraftLocales.RU_RU, "Фильтр плохих слов включен")
            }
        ),
        @SerialName("swearFilterDisabled")
        val disabled: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Swear filter disabled")
                translation(MinecraftLocales.RU_RU, "Фильтр плохих слов выключен")
            }
        ),
        @SerialName("swearFilterEnabledFor")
        internal val enabledFor: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Swear filter enabled for {player}")
                translation(MinecraftLocales.RU_RU, "Фильтр плохих слов включен для {player}")
            }
        ),
        @SerialName("swearFilterDisabledFor")
        internal val disabledFor: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "Swear filter disabled for {player}")
                translation(MinecraftLocales.RU_RU, "Фильтр плохих слов выключен для {player}")
            }
        ),
    )

    @Serializable
    data class Duel(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BDUEL&7] "),
        @SerialName("queued")
        internal val queued: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596You are in the duel queue. Position: &6%position%")
                translation(MinecraftLocales.RU_RU, "&#42f596Вы в очереди на дуэль. Место: &6%position%")
            }
        ),
        @SerialName("already_queued")
        val alreadyQueued: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18You are already in the queue")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Вы уже в очереди")
            }
        ),
        @SerialName("already_fighting")
        val alreadyFighting: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18You are already in a duel")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Вы уже в дуэли")
            }
        ),
        @SerialName("not_ready")
        val notReady: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18The duel arena is not ready")
                translation(MinecraftLocales.RU_RU, "&#db2c18Арена для дуэлей не готова")
            }
        ),
        @SerialName("queue_left")
        val queueLeft: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18You left the duel queue")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Вы вышли из очереди на дуэль")
            }
        ),
        @SerialName("not_queued")
        val notQueued: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18You are neither in the queue nor in a duel")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Вы не в очереди и не в дуэли")
            }
        ),
        @SerialName("queue_closed")
        val queueClosed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Duels are closed, the queue is cleared")
                translation(MinecraftLocales.RU_RU, "&#db2c18Дуэли закрыты, очередь очищена")
            }
        ),
        @SerialName("refused_dead")
        val refusedDead: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18You cannot join a duel while dead")
                translation(MinecraftLocales.RU_RU, "&#db2c18Мёртвые не могут выйти на дуэль")
            }
        ),
        @SerialName("refused_sleeping")
        val refusedSleeping: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18You cannot join a duel while sleeping")
                translation(MinecraftLocales.RU_RU, "&#db2c18Нельзя выйти на дуэль во сне")
            }
        ),
        @SerialName("refused_game_mode")
        val refusedGameMode: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Duels are for survival mode only")
                translation(MinecraftLocales.RU_RU, "&#db2c18Дуэли только для режима выживания")
            }
        ),
        @SerialName("refused_flight")
        val refusedFlight: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Turn flight off to join a duel")
                translation(MinecraftLocales.RU_RU, "&#db2c18Выключите полёт, чтобы выйти на дуэль")
            }
        ),
        @SerialName("refused_god_mode")
        val refusedGodMode: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Turn god mode off to join a duel")
                translation(MinecraftLocales.RU_RU, "&#db2c18Выключите неуязвимость, чтобы выйти на дуэль")
            }
        ),
        @SerialName("refused_ticket")
        val refusedTicket: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Your last duel has broken data, tell an admin")
                translation(MinecraftLocales.RU_RU, "&#db2c18Данные прошлой дуэли повреждены, сообщите админу")
            }
        ),
        @SerialName("start_failed")
        val startFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18The duel could not start")
                translation(MinecraftLocales.RU_RU, "&#db2c18Не удалось начать дуэль")
            }
        ),
        @SerialName("countdown")
        internal val countdown: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18The duel with &6%player% &#dbbb18starts in &6%seconds%")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Дуэль с &6%player% &#dbbb18начнётся через &6%seconds%")
            }
        ),
        @SerialName("started")
        val started: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596Fight!")
                translation(MinecraftLocales.RU_RU, "&#42f596Бой!")
            }
        ),
        @SerialName("victory")
        internal val victory: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596You won the duel against &6%player%")
                translation(MinecraftLocales.RU_RU, "&#42f596Вы победили в дуэли с &6%player%")
            }
        ),
        @SerialName("defeat")
        internal val defeat: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18You lost the duel to &6%player%")
                translation(MinecraftLocales.RU_RU, "&#db2c18Вы проиграли дуэль с &6%player%")
            }
        ),
        @SerialName("draw")
        val draw: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18Time is up, the duel is a draw")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Время вышло, ничья")
            }
        ),
        @SerialName("no_result")
        val noResult: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18The duel is closed without a result")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Дуэль закрыта без результата")
            }
        ),
        @SerialName("command_blocked")
        val commandBlocked: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Commands are blocked in a duel. Give up: &6/duel leave")
                translation(MinecraftLocales.RU_RU, "&#db2c18В дуэли команды недоступны. Сдаться: &6/duel leave")
            }
        ),
        @SerialName("point_saved")
        internal val pointSaved: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596Point &6%point% &#42f596is saved")
                translation(MinecraftLocales.RU_RU, "&#42f596Точка &6%point% &#42f596сохранена")
            }
        ),
        @SerialName("point_not_saved")
        val pointNotSaved: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18The point is not saved, see the server log")
                translation(MinecraftLocales.RU_RU, "&#db2c18Точка не сохранена, причина в логе сервера")
            }
        ),
        @SerialName("configuration_unreadable")
        val configurationUnreadable: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18duel.yml has an error, fix it and reload the plugin")
                translation(MinecraftLocales.RU_RU, "&#db2c18В duel.yml ошибка, исправьте её и перезагрузите плагин")
            }
        ),
        @SerialName("arena_ready")
        val arenaReady: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596The arena is ready")
                translation(MinecraftLocales.RU_RU, "&#42f596Арена готова")
            }
        ),
        @SerialName("arena_point_missing")
        val arenaPointMissing: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18Set all points: pos1, pos2, start1, start2, exit")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Задайте все точки: pos1, pos2, start1, start2, exit")
            }
        ),
        @SerialName("arena_different_worlds")
        val arenaDifferentWorlds: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18Corners and starts must be in one world")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Углы и точки старта должны быть в одном мире")
            }
        ),
        @SerialName("arena_too_low")
        internal val arenaTooLow: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#dbbb18The arena is lower than %blocks% blocks, raise pos1 or pos2"
                )
                translation(MinecraftLocales.RU_RU, "&#dbbb18Арена ниже %blocks% блоков, поднимите pos1 или pos2")
            }
        ),
        @SerialName("arena_start_outside")
        val arenaStartOutside: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18start1 and start2 must be inside the arena")
                translation(MinecraftLocales.RU_RU, "&#dbbb18start1 и start2 должны быть внутри арены")
            }
        ),
        @SerialName("arena_exit_inside")
        val arenaExitInside: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18exit must be outside the arena")
                translation(MinecraftLocales.RU_RU, "&#dbbb18exit должен быть вне арены")
            }
        ),
    )

    @Serializable
    data class Street(
        @SerialName("prefix")
        val prefix: LocalizedText = LocalizedText.shared("&7[&#DBB72BPLOT&7] "),
        @SerialName("claimed")
        val claimed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596The plot is yours")
                translation(MinecraftLocales.RU_RU, "&#42f596Участок ваш")
            }
        ),
        @SerialName("not_plot")
        val notPlot: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#db2c18There is no plot here: this is a road or land outside the street"
                )
                translation(MinecraftLocales.RU_RU, "&#db2c18Здесь нет участка: это дорога или земля вне улицы")
            }
        ),
        @SerialName("other_town")
        val otherTown: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18This plot belongs to another town")
                translation(MinecraftLocales.RU_RU, "&#db2c18Это участок другого города")
            }
        ),
        @SerialName("occupied")
        val occupied: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18This plot is already taken")
                translation(MinecraftLocales.RU_RU, "&#db2c18Этот участок уже занят")
            }
        ),
        @SerialName("already_has_plot")
        val alreadyHasPlot: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18You already have a plot, only one per player")
                translation(MinecraftLocales.RU_RU, "&#db2c18У вас уже есть участок, на игрока только один")
            }
        ),
        @SerialName("unavailable")
        val unavailable: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18The street is unavailable right now, try again later")
                translation(MinecraftLocales.RU_RU, "&#dbbb18Улица сейчас недоступна, попробуйте позже")
            }
        ),
        @SerialName("npc_placed")
        val npcPlaced: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596The NPC is placed")
                translation(MinecraftLocales.RU_RU, "&#42f596НПС поставлен")
            }
        ),
        @SerialName("npc_moved")
        val npcMoved: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596The NPC is moved here")
                translation(MinecraftLocales.RU_RU, "&#42f596НПС перенесён сюда")
            }
        ),
        @SerialName("npc_removed")
        val npcRemoved: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#42f596The NPC is removed")
                translation(MinecraftLocales.RU_RU, "&#42f596НПС убран")
            }
        ),
        @SerialName("npc_missing")
        val npcMissing: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18You do not have this NPC")
                translation(MinecraftLocales.RU_RU, "&#dbbb18У вас нет такого НПС")
            }
        ),
        @SerialName("not_own_plot")
        val notOwnPlot: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18NPCs can only be placed on your own plot")
                translation(MinecraftLocales.RU_RU, "&#db2c18НПС можно ставить только на своём участке")
            }
        ),
        @SerialName("npcs_loading")
        val npcsLoading: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#dbbb18NPCs are still loading, try again in a minute")
                translation(MinecraftLocales.RU_RU, "&#dbbb18НПС ещё загружаются, попробуйте через минуту")
            }
        ),
        @SerialName("unsafe_name")
        val unsafeName: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(
                    MinecraftLocales.EN_US,
                    "&#db2c18Your nickname cannot be used in an NPC command: only A-Z, 0-9 and _ . - are allowed"
                )
                translation(
                    MinecraftLocales.RU_RU,
                    "&#db2c18Ваш ник нельзя подставить в команду НПС: разрешены только латиница, цифры и _ . -"
                )
            }
        ),
        @SerialName("npc_failed")
        val npcFailed: LocalizedText = prefix.concat(
            LocalizedText.build {
                translation(MinecraftLocales.EN_US, "&#db2c18Could not change the NPC, tell the administration")
                translation(MinecraftLocales.RU_RU, "&#db2c18Не получилось изменить НПС, сообщите администрации")
            }
        )
    )
}
