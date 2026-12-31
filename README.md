<p align="center">
  <img src="assets/logo.png" alt="AspeKt Logo" width="160"/>
</p>

<h1 align="center">AspeKt</h1>
<p align="center"><strong>A lightweight, Kotlin-powered essentials plugin for Paper, Forge & NeoForge servers</strong></p>

---

## What is AspeKt?

**AspeKt** is a modular essentials plugin for Minecraft servers built entirely in **Kotlin**. It ships a curated set of survival-quality features — land claims, teleportation, chat games, money drops, tree-capitation, player protection, and more — without the bloat of traditional "kitchen-sink" plugins.

Originally built for the **EmpireProjekt** community ([empireprojekt.ru](https://empireprojekt.ru)), AspeKt is free and open to all server owners. Licensed under **MIT**.

**Downloads:** [GitHub Releases](https://github.com/Astra-Interactive/AspeKt/releases) · [Modrinth](https://modrinth.com/project/6NpNwzA1)

---

## Supported Platforms

| Platform       | Minecraft                    | Feature set                         |
|----------------|------------------------------|-------------------------------------|
| **Paper**      | 26.1.2 (`api-version: 1.18`) | The full survival feature set below |
| **Forge**      | 1.20.1 (Forge 47.4.12)       | Auth, Claims, RTP, SetHome, TPA     |
| **NeoForge**   | 1.21.1 (NeoForge 21.1.248)   | Auth, Claims, RTP, SetHome, TPA     |
| **BungeeCord** | 26.1                         | Online-count simulator              |

Every module stores its files in the plugin data folder: `plugins/AspeKt/` on Paper, `config/AspeKt/` on Forge/NeoForge. The config files of a module are generated with defaults when the module is first switched on and are reloaded live with `/aesreload`.

---

## Modules

`modules.yml` in the plugin data folder lists every module with `true` or `false`. It is created on the first start with every module **off**: set the ones you need to `true` and run `/aesreload` or restart the server.

Paper:

```yaml
menu: false
broadcast: false
sit: false
claims: false
money_drop: false
playtime_reward: false
auto_crop: false
newbee: false
antiswear: false
money_advancements: false
chat_game: false
tree_capitator: false
restrictions: false
ore_generation: false
inventory_sort: false
jail: false
invisible_item_frames: false
gathering: false
sethome: false
pvp_guard: false
duel: false
```

Forge (on NeoForge the key inside `auth` is `neoforge`):

```yaml
auth:
  forge: false
claims: false
sethome: false
tpa: false
rtp: false
```

- `auth` has no switch of its own: it works when the key inside it is `true`. An empty `auth:` or no `auth` key means it is off.
- A key that is not in the file means the module is off.
- `/aesreload` starts the modules that became `true` and stops the ones that became `false`. The other running modules are not restarted, they only read their config files again.
- When `modules.yml` cannot be read, the reason is in the server log and the file stays as it is. On `/aesreload` the running modules keep running; on a server start every module is off.
- A module that fails to start or to reload is named in the server log and stays off, the others go on. The next `/aesreload` tries it again.

---

## Soft Dependencies

These plugins are **optional** on Paper. AspeKt integrates with them when present:

| Plugin           | Integration                                                                                                                             |
|------------------|-----------------------------------------------------------------------------------------------------------------------------------------|
| **Vault**        | All money features (MoneyDrop, ChatGame, MoneyAdvancements, PlaytimeReward, menu prices) pay through the server's default Vault economy |
| **EssentialsX**  | Economy fallback when no Vault economy is registered; powers `/rtpbypass`; its god mode keeps a player out of a Duel                    |
| **packetevents** | Required for the AntiSwear packet-level chat filter — without it no filtering happens                                                   |
| **LuckPerms**    | On Forge/NeoForge, required for permission checks on non-op players (fallback: op level 4). On Paper required for the NewBee permissions; for everything else any permission plugin works |
| **PlaceholderAPI** | Placeholder `%aspektduel_wins%` of the Duel module                                                                                    |

> Money features require an economy provider (a Vault-compatible economy or EssentialsX) to actually pay players. A built-in multi-currency economy module (`/ekon`) exists in the codebase but is not enabled in current builds.

---

## Features

### 🏠 Claims

> **Platform:** Paper · Forge · NeoForge

Chunk-based land protection. Players claim the chunk they stand in and control exactly what is allowed inside it.

**Commands** — all subcommands require `aspekt.admin_claim`, which also **bypasses** claim protection:

| Command                            | Description                                                |
|------------------------------------|------------------------------------------------------------|
| `/claim claim`                     | Claim the chunk you are standing in                        |
| `/claim unclaim`                   | Unclaim the chunk you are standing in                      |
| `/claim map`                       | Display a 5 × 5 minimap of nearby claims                   |
| `/claim flag <flag> <true\|false>` | Toggle a protection flag on the current chunk (owner only) |
| `/claim add <player>`              | Grant a player member access to your claim                 |
| `/claim remove <player>`           | Revoke a player's member access                            |

**Chunk flags** (all `false` — i.e. blocked for outsiders — when a chunk is first claimed):

| Flag                      | Controls                                            |
|---------------------------|-----------------------------------------------------|
| `ALLOW_BREAK`             | Block breaking                                      |
| `ALLOW_PLACE`             | Block placement, pistons, portals                   |
| `ALLOW_INTERACT`          | Block/entity interaction, item frames, armor stands |
| `ALLOW_EXPLODE`           | Explosion damage, placing TNT/lava                  |
| `ALLOW_EMPTY_BUCKET`      | Emptying buckets (water/lava)                       |
| `ALLOW_SPREAD`            | Fire and lava spreading                             |
| `ALLOW_RECEIVE_DAMAGE`    | Damage to players inside the claim                  |
| `ALLOW_HOSTILE_MOB_SPAWN` | Hostile mob spawning                                |
| `ALLOW_ICE_MELT`          | Ice melting                                         |

Owners and members bypass all flags. On Forge/NeoForge the protection covers break, place, interact, and explosions. Claim data is stored per owner in `<datafolder>/claims/`.

---

### 🌲 TreeCapitator

> **Platform:** Paper

Fells an entire tree by breaking a single log **while sneaking** with an axe.

**Mechanics:**

- Trigger: break any log (including stripped logs and Crimson/Warped stems) while sneaking and holding an axe.
- Recursively breaks all connected logs — and leaves, if enabled — up to the configured depth limit.
- Applies normal axe durability per block, respecting the Unbreaking enchantment. With `break_axe: false` the axe never breaks.
- Optionally replants a sapling (oak, dark oak, spruce, acacia, birch, jungle) on the dirt below the original log.

**Config** (`config.yml`):

| Key                      | Default | Description                                           |
|--------------------------|---------|-------------------------------------------------------|
| `destroy_limit`          | `16`    | Maximum recursion depth of a single chop              |
| `damage_axe`             | `true`  | Apply durability damage to the axe                    |
| `break_axe`              | `true`  | Allow the axe to break from durability loss           |
| `replant`                | `true`  | Automatically place a sapling after chopping          |
| `replant_max_iterations` | `16`    | How far down to search for a dirt block to replant on |
| `destroy_leaves`         | `true`  | Remove leaves when the tree is felled                 |

---

### 🎛️ Menu

> **Platform:** Paper

Define fully custom GUI menus in YAML — no coding required. Each file in `plugins/AspeKt/menu/` is one menu; the folder is created empty on first run.

**Commands:**

| Command              | Permission | Description                                          |
|----------------------|------------|------------------------------------------------------|
| `/menu`              | —          | Open the menu with `command: menu`, or the first file by name |
| `/menu <name>`       | —          | Open the menu whose `command` value matches `<name>` |
| `/invclose <player>` | —          | Close another player's open inventory                |

**Menu file format** (`plugins/AspeKt/menu/<anything>.yml`):

```yaml
size: S                             # XXS=9, XS=18, S=27, M=36, L=45, XL=54 slots
command: shop                       # Token used with /menu <name>
title: "&6Server Shop"              # Legacy & and &#RRGGBB color codes
update_interval: 5000               # Optional auto-refresh interval in ms; omit to disable
items:
  diamond_deal:
    index: 13                       # Slot index (0-based)
    name: "&bDiamond"
    material: DIAMOND               # Bukkit Material name
    amount: 1
    custom_model_data: 0
    lore:
      - "&7Costs &a100$"
    permission: "myserver.shop.diamond"   # Optional node required to click
    price:
      type: money                   # money | nothing
      amount: 100.0
    reward:
      type: console_command         # console_command | player_command | nothing
      commands:
        - "give {PLAYER} diamond 1"
    visibility_conditions: # Item hidden unless any condition passes
      - type: permission
        permission: "myserver.shop.vip"
        is_inverted: false
    clickable_conditions: # Item not clickable unless any condition passes
      - type: permission
        permission: "myserver.shop.buy"
```

`{PLAYER}` in reward commands is replaced with the clicking player's name. Items can never be taken out of a menu. `money` prices require an economy provider.

---

### 🪑 Sit

> **Platform:** Paper

Players can sit on stairs and slabs by right-clicking them with an empty hand (while not sneaking). `/sit` seats you right where you stand.

| Command | Permission | Description                   |
|---------|------------|-------------------------------|
| `/sit`  | —          | Sit down at your current spot |

**Mechanics:**

- Refuses to seat you inside blocks, too far from the clicked seat, in mid-air, or while flying.
- Players stand up automatically on death, teleport, disconnect, or dismount.

No config: `sit` in [`modules.yml`](#modules) switches both the click-to-sit and `/sit`.

---

### 🧩 ChatGame (Quiz)

> **Platform:** Paper

Periodically posts a challenge in chat. The first player to answer with `/quiz` wins a money reward.

| Command          | Permission | Description                                |
|------------------|------------|--------------------------------------------|
| `/quiz <answer>` | —          | Submit your answer to the active challenge |

**Config** (`chat_game.yml`):

```yaml
timer:
  initialDelaySeconds: 10      # Delay before the first game
  delaySeconds: 300            # Interval between games
defaultReward:
  type: "MONEY"
  minAmount: 0.0
  maxAmount: 100.0
  currency_id: null            # null = default economy
chat_games:
  - type: "RIDDLE"
    question: "Висит груша нельзя скушать"
    answer: "Лампа"
    reward: null                 # null = use defaultReward
  - type: "SUM_OF_TWO"
    reward: null
  - type: "TIMES_OF_TWO"
    reward: null
  - type: "EQUATION_EASY"
    reward: null
```

**Game types:**

| Type                 | Description                                          |
|----------------------|------------------------------------------------------|
| `RIDDLE`             | Custom question with a fixed answer                  |
| `SUM_OF_TWO`         | Random addition problem                              |
| `TIMES_OF_TWO`       | Random multiplication problem                        |
| `EQUATION_EASY`      | Simple linear equation (e.g. `x + 3 = 7`)            |
| `EQUATION_QUADRATIC` | Quadratic equation — either root wins (experimental) |
| `ANAGRAM`            | Scrambled word from your `words:` list               |

Answers are case-insensitive; multi-word answers work without quotes. The reward is a random whole amount between `minAmount` and `maxAmount`.

While the file cannot be read, the module runs on the default values and the console says so with the reason. The file stays as it is; fix it and run `/aesreload`.

---

### 🐣 NewBee (New Player Permissions)

> **Platform:** Paper

Gives new players extra permissions until they have played for the configured time. By default they can use `/back` of **EssentialsX** to return to the place of their death during their first hour.

**Config** (`newbee.yml`):

```yaml
newbee_duration: "0d1h"        # Playtime during which a player is new (duration string, at least 1m)
permissions:                   # Permissions held during that time
  - "essentials.back"
  - "essentials.back.ondeath"
is_join_message_enabled: true  # Tell a new player about it in chat on every join
```

**Mechanics:**

- Playtime is the vanilla play time statistic, so only time spent on the server counts.
- The permissions are given through **LuckPerms**, which is required for this module. Without it nothing is given, no chat line is sent, and an error in the server log says so.
- They are temporary, in-memory LuckPerms nodes: LuckPerms never saves them and ends them by itself while the player is online; no rejoin is needed. The same permission given by an administrator to the player or to a group is not touched.
- The time left is calculated from the playtime on join and on `/aesreload`, and then runs by the clock. The playtime grows slower during server lag or on the death screen, so the permissions can end early in that session; the rest is given on the next join.
- They are taken back when the player quits, and when the module is switched off or the plugin is disabled. `/aesreload` applies a changed list or duration to online players.
- Take the listed permissions away from the default group, otherwise every player keeps them.
- Wrong values are reported in the server log: a `newbee_duration` below one minute is replaced by the default, and a blank entry of `permissions` is skipped. An empty list grants nothing and sends no chat line.
- When a value cannot be read (for example `newbee_duration: abc`) or the file is not valid YAML (for example a missing bracket), at start or on reload, the module runs on the default values and the console says so with the reason. The file stays as it is, and a file with the defaults is written next to it as `newbee.default.yml`; fix the file and run `/aesreload`.
- The chat line is in `translations.yml`, section `newbee`: `welcome_back_permissions` when the list has both `essentials.back` and `essentials.back.ondeath`, `welcome_other_permissions` for any other list. `%duration%` is `newbee_duration`, written with `duration_minutes`, or with `duration_minutes_seconds` when it does not end on a whole minute.

---

### ⚔️ PvpGuard

> **Platform:** Paper

Cancels the harm players do to each other in every world. Harm by mobs, by the world and by the player's own arrows, potions or explosions stays as it is.

**Config** (`pvp_guard.yml`):

```yaml
protection: # true = cancel this kind of harm between players
  melee: true           # Hits, sweeping edge, thorns, and the push and dismount of a spear
  projectile: true      # Arrows, tridents, snowballs, eggs, fireworks, fireballs
  potion: true          # Splash and lingering potions with at least one harmful effect
  pet: true             # Bites of tamed animals, also while their owner is offline
  explosion: true       # Damage of TNT, TNT minecarts, end crystals and creepers set off by a player, also after the player left
  fire: true            # Being set on fire by Fire Aspect, Flame or a player's lightning
  lightning: true       # Lightning called by a player's trident
  fishing_rod: true     # Being pulled by a fishing rod, also in a boat or on a horse
  wind_charge: true     # Damage of a wind charge and the push of every explosion
  bed_and_anchor: true  # Explosion of a bed or a respawn anchor clicked by a player
  mace_smash: true      # Push of players around the target of a mace smash
```

**Mechanics:**

- While a value cannot be read, or the file is not valid YAML, the module runs on the default values, so every kind of harm in `protection` is cancelled, and the console says so with the reason. The file stays as it is; fix it and run `/aesreload`.
- `wind_charge` cancels the push of a wind charge, TNT, a TNT minecart, an end crystal, a creeper, a bed and a respawn anchor set off by another player: with `explosion: false` or `bed_and_anchor: false` they hurt players but do not push them.
- With `wind_charge: false` a player whose damage is cancelled is not pushed either. The push comes through only when the player was hurt less than half a second before and the TNT, TNT minecart or crystal was set off by a player who is online.
- Harm without a known culprit is not cancelled: fire on a block, falling sand, lava from a bucket, the push of a mace with Wind Burst, TNT and TNT minecarts lit by redstone or a dispenser, TNT lit by fire, also when a player placed that fire.
- The player who lit TNT, a TNT minecart or a creeper is remembered until it is gone, also after leaving. The same player answers for TNT set off by that explosion, by an end crystal, a bed or a respawn anchor. A server restart, and switching the module off and on, forget all of this; then only TNT and creepers lit directly by a player who is online still have a culprit.

---

### 🤺 Duel

> **Platform:** Paper

One-on-one fights in one arena. Two players from the queue are moved into the arena, and after the countdown they fight until one of them would die. Nobody loses items or experience, and both return to the place they came from; a player who quits returns at the exit.

| Command                                      | Permission        | Description                                                            |
|----------------------------------------------|-------------------|------------------------------------------------------------------------|
| `/duel join`                                 | —                 | Join the queue                                                         |
| `/duel leave`                                | —                 | Leave the queue, or give up the fight                                  |
| `/duel set <pos1\|pos2\|start1\|start2\|exit>` | `aspekt.duel.set` | Save your position, with the head rotation, as this point of the arena |

**Placeholder** (requires PlaceholderAPI): `%aspektduel_wins%` — the number of won duels, `0` for a player without wins.

**Config** (`duel.yml`):

```yaml
arena: # Written by /duel set
  pos1: null            # Two opposite corners. The arena is at least bounds.min_height blocks high
  pos2: null
  start1: null          # Inside the arena
  start2: null
  exit: null            # Outside the arena
countdown:
  duration_seconds: 5   # 0..60
  can_move: false
  can_use_items: false  # With true a potion thrown in the countdown works on the thrower only
  quit_outcome: DEFEAT  # DEFEAT | NO_RESULT: what leaving during the countdown means
time_limit:
  duration_seconds: 300 # 1..3600
  outcome: DRAW         # DRAW | HEALTHIER_WINS: what happens when the time is up
start:
  restore_health: true  # Both start with full health
  restore_food: true
  remove_effects: true  # Take all effects off before the fight. With any value both get the effects from before the fight after it, with the same time left
finish:
  restore_condition: true # After the fight, health, food, saturation, exhaustion and fire of both fighters are what they were before it
  restore_loser_health: true # Only with restore_condition: false
  min_win_duration_seconds: 30 # 0..3600: an earlier surrender or quit is a defeat that adds no win. A knockout always counts
items:
  spend_durability: false
  can_drop: false
  can_pick_up: false    # Items and arrows lying in the arena, own shot arrows too. An item a fighter dropped and a trident they threw are always for that fighter only
  can_throw_trident_without_loyalty: false
bounds:
  behaviour: WALL       # WALL | DEFEAT: whether the border stops a fighter or leaving means defeat
  min_height: 3         # 2 or more: the least height of the arena in blocks
teleports: # Only inside the arena; an outward throw is spent for nothing
  can_use_ender_pearl: true
  can_use_chorus_fruit: true
damage:
  passing_causes:       # Damage with no player and no mob behind it that hurts a fighter
    - POISON
    - WITHER
    - FIRE_TICK
    - MAGIC
commands:
  allowed:              # Commands allowed in a fight; "duel leave" always works
    - "duel leave"
```

`damage.passing_causes` also accepts `FIRE`, `LAVA`, `HOT_FLOOR`, `CAMPFIRE`, `FALL`, `FLY_INTO_WALL`, `DROWNING`, `FREEZE`, `STARVATION`, `CONTACT`, `SUFFOCATION`, `BLOCK_EXPLOSION` and `LIGHTNING`.

**Mechanics:**

- The file is created with every key when the module is first switched on; a file of an older version that holds only `is_enabled` is filled in the same way. After that the plugin writes `duel.yml` only on `/duel set`, which rewrites the whole file: comments are lost and missing keys get their defaults. If the file cannot be written, the point is not saved and the command says so. A file that already holds a comment or another key is not filled in; the missing keys use their defaults.
- There is one fight at a time, the others wait in order. A player with god mode, with flight, in another game mode than survival, dead or asleep is not admitted; this is checked on `/duel join` and again before the fight.
- A fighter is hurt only by the opponent, by themselves and by `damage.passing_causes`. Hits, potions, fire, pushes and fishing rods of anybody else have no effect.
- The lethal hit is cancelled and ends the fight, so a totem is not spent. A fighter who dies anyway, for example by a command of another plugin, keeps the items and the experience.
- Leaving the server, a kick and `/duel leave` are a defeat. Fighters cannot use other commands, open containers, place or break blocks, and every teleport by a command or by another plugin is cancelled: to take a player out of a fight, kick them.
- The game mode of a fighter cannot be changed until the fight is over, and flight switched on in the fight is taken away.
- Changed points and settings apply from the next fight.
- `/aesreload` with a broken `duel.yml` or `duel_wins.yml`, switching the module off and stopping the server close the fight without a result and take both players out. The reason is in the log: a wrong value is named with its key, duels stay closed until it is corrected, and the file is not changed.
- After a crash the players keep their items, get their effects and their condition back and appear at the exit when they join. This needs the module to be switched on. A player who has left the arena by then, for example while the module was off, stays where they are and keeps the present effects; the effects from before the fight are added to them. With `remove_effects: false` nothing is added, because nothing was removed.
- If the saved data of an unfinished duel cannot be read, it is kept, the reason is in the log on every join, and the player is not admitted to duels.
- A player who joins the server inside the arena is moved to the exit.
- A player who was falling or gliding when the fight started returns to the exit.
- An ender pearl thrown in a fight disappears when the fight ends, so it cannot take anybody back into the arena. It is not given back.
- Wins are stored in `duel_wins.yml`. A win counts at once and is written in the background; switching the module off and stopping the server wait for the write. If a write fails, the reason is in the log, the count stays in memory and is written again on the next win, on `/aesreload` and when the module or the server stops. A hand edit of the file needs `/aesreload`; while a write is failing, the count in memory replaces it.

**Server setup:**

- Claims: every chunk of the arena needs `ALLOW_RECEIVE_DAMAGE: true` and `ALLOW_INTERACT: true`. Without the second one a potion, a bow or a shield does not work while the player looks at a near block.
- HuskTowns: `allow_friendly_fire: true`, or residents of one town cannot fight; `wars.enabled: false`; `pvp: true` for the wilderness in `rules.yml`. Keep the arena out of towns.
- No global PvP ban, such as `pvp=false`, and no scoreboard teams without friendly fire: they block the damage before any plugin sees it.
- **PvpGuard** is a separate module. With it switched on only the two fighters can hurt each other; switching duels off leaves PvP closed.
- A leaderboard, for example of ajLeaderboards, can use the placeholder: `/ajlb add aspektduel_wins`.

---

### ⛓️ Jail

> **Platform:** Paper

Confine players to designated jail locations for a set duration.

| Command                               | Permission           | Description                            |
|---------------------------------------|----------------------|----------------------------------------|
| `/jail list`                          | `aspekt.jail.list`   | List all defined jails                 |
| `/jail create <name>`                 | `aspekt.jail.create` | Create a jail at your current location |
| `/jail delete <name>`                 | `aspekt.jail.delete` | Delete a jail (must have no inmates)   |
| `/jail inmate <jail> <player> <time>` | `aspekt.jail.inmate` | Send a player to jail for a duration   |
| `/jail free <player>`                 | `aspekt.jail.free`   | Release a jailed player immediately    |

**Time format:** compound duration strings — `30s`, `10m`, `1h30m`, `3w4d6h10m30s`.

**Mechanics:**

- Inmates are teleported to the jail; on release (automatic or manual) they return to their pre-jail location.
- All commands and interactions are blocked while jailed; relogging or respawning teleports the inmate straight back.
- Release is checked every 10 seconds.

---

### 🤬 AntiSwear

> **Platform:** Paper · requires **packetevents**

Per-player profanity filter that replaces matched text with `****` — each player sees chat filtered according to their **own** setting.

| Command                           | Permission | Description                          |
|-----------------------------------|------------|--------------------------------------|
| `/swearfilter <on\|off>`          | —          | Toggle the swear filter for yourself |
| `/swearfilter <on\|off> <player>` | —          | Toggle the filter for another player |

**Mechanics:**

- Regex-based detection with broad coverage of Russian profanity and common evasion patterns (the word list is compiled in, not configurable).
- Filters at the packet level in both directions: your outgoing messages and every message you receive.
- Enabled by default for every player; the preference persists across sessions.
- Without the **packetevents** plugin installed, no filtering happens.

---

### 📢 AutoBroadcast

> **Platform:** Paper

Sends periodic announcements to all online players, cycling round-robin through the configured list.

**Config** (`announcements.yml`) — ships with an empty list:

```yaml
interval: 300                  # Seconds between announcements
announcements:
  welcome:
    type: TEXT                 # Chat message
    text: "&6Welcome to the server!"
  hint:
    type: ACTION_BAR           # Action bar
    text: "&7Use &a/menu &7to open the shop"
  event:
    type: BOSS_BAR             # Boss bar draining over duration_seconds
    text: "&cEvent starting soon!"
    barColor: RED              # PINK | BLUE | RED | GREEN | YELLOW | PURPLE | WHITE
    duration_seconds: 10
```

Text supports legacy `&` codes and `&#RRGGBB` hex colors.

---

### 📅 Gathering

> **Platform:** Paper

Weekly gatherings: players are told in advance, and while a gathering runs everyone sees a boss bar with the time left. A gathering starts by its schedule or by a command.

| Command                            | Permission                | Description                                                                |
|------------------------------------|---------------------------|----------------------------------------------------------------------------|
| `/gathering`                       | —                         | What runs now, how much time is left, and when the next gathering is       |
| `/gathering start <id> [duration]` | `aspekt.gathering.manage` | Start a gathering by hand; without a duration the one of the file is taken |
| `/gathering stop`                  | `aspekt.gathering.manage` | Stop the running gathering                                                 |

**Config** (`gathering.yml`) — created with these defaults when the module is first switched on. After that the plugin never rewrites the file, so your comments stay; a missing key uses its default:

```yaml
tick_interval: 1s              # How often the bar and the schedule are updated, from 1s to 1m
missed_after: 1m               # A message that is later than this is a missed one (the server was down)
missed_announcements: SINGLE   # SINGLE — one message with the real time left | SKIP — stay silent
missed_announcements_wait_for_players: true # Hold a missed message until somebody is online
start_message: true            # Tell everyone when a gathering starts
end_message: false             # Tell everyone when a gathering ends
notice_commands: []            # Console commands for every message to the players, %message% is its text
notice_commands_locale: null   # The language of %message% for these commands, for example ru_ru; null — the default language
restart_after_stop: false      # true — stopping an early start keeps the scheduled start of the same day
early_start: OWN_DURATION      # OWN_DURATION — an early start lasts its own duration | SCHEDULED_END — until the scheduled end
early_start_window: 3h         # A start by hand this long before the schedule counts as the scheduled one;
                               #   an earlier one counts too if it is to last until the scheduled start
manual_overlap: REFUSE         # A start by hand that would overlap another scheduled gathering:
                               #   REFUSE — is refused
                               #   SKIP_SCHEDULED — wins, the scheduled one does not start
                               #   REPLACE — runs until the scheduled one starts and takes its place, the bar counts to that moment
time_format: "HH:mm"           # A start that is today
date_time_format: "dd.MM HH:mm" # A start on another day
gatherings: {}
```

**A gathering**, here every Sunday from 20:00 to 22:00 Moscow time:

```yaml
gatherings:
  sunday:                      # The id for the commands: latin letters, digits, _ - . +
    name: "Воскресный вечер"
    bar_text: "&6Воскресный вечер: &fобход улицы, осталось &6%time%" # %time% and %name%
    bar_color: BLUE            # PINK | BLUE | RED | GREEN | YELLOW | PURPLE | WHITE
    bar_style: PROGRESS        # PROGRESS | NOTCHED_6 | NOTCHED_10 | NOTCHED_12 | NOTCHED_20
    bar_drains: true           # false — the bar stays full
    duration: 2h               # From 1s, shorter than 7 days
    schedule:                  # Leave it out for a gathering that is only started by hand
      day: SUNDAY
      time: "20:00"
      time_zone: Europe/Moscow
    announce_before: [1d, 1h, 10m] # [] — no messages in advance
```

`name`, `bar_text` and `duration` are required. `name` and `bar_text` may be a map of language codes, as in [Localization](#localization). The bar is one for everyone, so its text is in one language, the first one of the map; the other messages are in the `gathering` section of `translations.yml`.

**Notice commands** repeat the messages somewhere else, for example in Telegram and Discord through another plugin:

```yaml
notice_commands: ["mbsend all %message%"]
notice_commands_locale: ru_ru
```

- `%message%` is the chat message without colours, in one line. Commands are written without `/`.
- Every command runs once per message, whether anybody is online or not: for each `announce_before` moment, for a start when `start_message` is `true` and for an end when `end_message` is `true`. A message that is not sent to the chat runs no command. A late message follows `missed_announcements`; while `missed_announcements_wait_for_players` is `true`, it waits for a player, and so do its commands.
- `notice_commands_locale` is the language of `%message%`, a code like `ru_ru` or `en_us`: of the message and the time units from the `gathering` section of `translations.yml` and of the `name` of the gathering. A text without that language is sent in its default language, the first one of its map. Players still read the chat in their client language.
- Without `notice_commands_locale`, or when it is `null` or blank, every text is sent in its default language.
- A value that is not a language code (`ru-ru`, `русский`) pauses the gatherings until it is fixed, like any other value that cannot be read; the reason is in the console.
- An unknown or failed command is written to the console log, the gathering goes on.
- A file without these keys works as before; add them by hand.

**Mechanics:**

- A restart does not repeat a message and does not lose a running gathering: it goes on with the time that is left. The state is in `.temp/gathering.json`.
- A server that comes up in the middle of a scheduled gathering starts it at once, until its scheduled end.
- One gathering runs at a time. A scheduled one whose start is covered by the running one is skipped (`manual_overlap: REPLACE` is the exception for a start by hand): it is not announced and `/gathering` does not show it as the next one. When the running one ends or is stopped before that start, the messages go on as usual. Give scheduled gatherings times that do not overlap: until the first one starts, the second one is announced too; when the file is loaded, the console names every overlapping pair.
- A stopped gathering does not start again on the same day if it was started by the schedule or by hand with the start counted as the scheduled one (the reply says so); `restart_after_stop` changes that for an early start. After a start by hand that was not counted the scheduled one starts as usual.
- `/aesreload` applies the whole file, the duration too: the end is counted again from the start. A duration given in the command is kept. A running gathering that was removed from the file ends.
- A value that cannot be read (`duration: 1x`, `day: SUNDEY`, a missing `name`) pauses all gatherings: nothing starts and no bar is shown until it is fixed, the reason is in the console and the file is not changed. A gathering with a wrong id or a duration out of range is only skipped, the others go on; if it was already running, it goes on without the bar until the value is fixed.

---

### 📦 InventorySort

> **Platform:** Paper

Sorts any inventory with a single gesture.

- **Shift + right-click** inside an inventory (chest or your own) sorts its contents.
- Each click advances to the next sort mode, cycling through type, name, wool color, glass color, block kind, and tool kind — each ascending and descending.
- The default shift-click item transfer is cancelled, so no items move accidentally.

No commands or config.

---

### 🔥 Restrictions

> **Platform:** Paper

Per-world toggles for destructive game mechanics, independent of claims.

**Config** (`restrictions.yml`) — every rule has the same shape:

```yaml
explosion:
  damage_creeper: # Creeper explosions deal no block damage
    is_enabled: true
    restricted_in_worlds: [ ]   # Empty list = every world
    invert: false              # true = restrict everywhere EXCEPT the listed worlds
  destroy: # Explosion block destruction in general
    is_enabled: true
    restricted_in_worlds: [ ]
    invert: false
place:
  tnt: { is_enabled: true, restricted_in_worlds: [ ], invert: false }
  lava: { is_enabled: true, restricted_in_worlds: [ ], invert: false }
spread:
  lava: { is_enabled: true, restricted_in_worlds: [ ], invert: false }
  fire: { is_enabled: true, restricted_in_worlds: [ ], invert: false }
```

> ⚠️ The defaults restrict **everything everywhere**: TNT placement, lava placement, fire/lava spread, and explosion block damage are all blocked out of the box. Set `is_enabled: false` on the rules you want to allow. Lighting fires with flint and steel stays allowed. Restricted actions are cancelled silently.

---

### 💸 MoneyDrop

> **Platform:** Paper

Mobs and blocks drop physical money items (a golden coin) that players pick up to receive the amount.

**Config** (`money_drop.yml`) — ships empty; the module does nothing until you add entries:

```yaml
money_drop:
  diamond_ore:
    from: "DEEPSLATE_DIAMOND_ORE"   # Material name (block break) or EntityType name (mob kill)
    chance: 25.0                    # Drop chance in percent (0–100)
    min: 10.0                       # Minimum amount
    max: 50.0                       # Maximum amount (exclusive)
    currencyId: null                # null = default economy
```

**Mechanics:**

- Drops only when a player causes the break/kill; walking over the coin credits the amount to your balance.
- Hoppers and droppers cannot collect money items.
- Anti-farm: each block location only pays once per 30 days, and player-placed or piston-moved blocks never pay out.

---

### 🌾 AutoCrop

> **Platform:** Paper

Harvest and instantly replant mature crops by right-clicking them with a hoe.

**Mechanics:**

- Right-click a fully grown crop (wheat, potatoes, carrots, beetroots, sweet berries) while holding a hoe.
- The harvest radius scales with the hoe tier: wooden 2 → netherite 7.
- Crops reset to age 0 (auto-replanted); the crop item and its seeds are dropped; the hoe takes normal durability damage.
- A dupe-prevention lock stops the same block paying out twice in quick succession.

**Config** (`auto_crop.yml`):

| Key       | Default | Description                                      |
|-----------|---------|--------------------------------------------------|
| `min`     | `0`     | Minimum drop roll per harvested crop             |
| `max`     | `0`     | Maximum drop roll (exclusive) per harvested crop |

> ⚠️ Set `max` strictly greater than `min` (e.g. `min: 1`, `max: 3`) — the shipped `0`/`0` default is not a valid roll range.

---

### 🏆 MoneyAdvancements

> **Platform:** Paper

Awards currency when a player completes a Minecraft advancement, scaled by its type.

**Config** (`money_advancements.yml`):

```yaml
challenge: 5000    # Reward for a Challenge-type advancement
goal: 1000         # Reward for a Goal-type advancement
task: 1000         # Reward for a Task-type advancement
currency_id: null  # null = default economy
```

While the file cannot be read, the module runs on the default values and the console says so with the reason. The file stays as it is; fix it and run `/aesreload`.

---

### ⏱️ PlaytimeReward

> **Platform:** Paper

Pays a fixed reward every time a player accumulates the configured amount of playtime, then the counter restarts.

**Config** (`playtime_reward.yml`):

```yaml
reward_amount: 10.0            # Amount paid per completed period
required_minutes: "0d1h"       # Playtime needed per reward (duration string)
check_interval_seconds: "0d1m" # How often progress is checked (duration string)
```

Durations use compound strings like `30m`, `1h30m`, `3w4d6h10m30s`. Per-player progress is persisted across restarts.

While the file cannot be read, the module runs on the default values and the console says so with the reason. The file stays as it is; fix it and run `/aesreload`.

---

### ⛏️ OreGeneration

> **Platform:** Paper

Thins out ore veins and chest loot to make resources scarcer on survival servers. Two independent features, two config files:

**World generation** (`ore-generation.yml`) — in **newly generated chunks**, each configured ore block is replaced by its host stone (stone/deepslate/netherrack) with the given chance:

```yaml
# The chance in range [0.0, 1.0] of the ore will be excluded
ores:
  "COAL_ORE": 0.5
  "IRON_ORE": 0.5
  "DIAMOND_ORE": 0.5
  "ANCIENT_DEBRIS": 0.5
  # ... ships with all 19 vanilla ores at 0.5
```

**Loot chests** (`loot-generation.yml`) — each unit of a configured item in naturally generated loot is independently removed with the given chance:

```yaml
enabled: true
# The chance in range [0.0, 1.0] that each unit of the loot item will be excluded
items:
  "COAL": 0.5
  "DIAMOND": 0.5
  "NETHERITE_INGOT": 0.5
  # ... ships with 17 valuables at 0.5
```

Existing terrain is not affected.

While `ore-generation.yml` or `loot-generation.yml` cannot be read, the default values of that file are used and the console says so with the reason. The other file keeps its own values. The broken file stays as it is; fix it and run `/aesreload`.

---

### 🖼️ InvisibleItemFrames

> **Platform:** Paper

Toggle item frame visibility and glow with **sneak + right-click**. Each click cycles the frame through four states: visible → invisible → invisible + glowing → visible + glowing. No commands or config; see `/atemframe` below for the admin bulk tool.

---

### 🔐 Auth

> **Platform:** Forge · NeoForge

Login/registration gate for offline-mode servers.

| Command                          | Permission          | Description                       |
|----------------------------------|---------------------|-----------------------------------|
| `/register <password> <confirm>` | —                   | Create a new account              |
| `/login <password>` (alias `/l`) | —                   | Log in to your existing account   |
| `/unregister <username>`         | `aspekt.unregister` | Delete a player's account (admin) |

**Mechanics:**

- Unauthenticated players are frozen in place; block breaking, interaction, attacking, item use, and item pickup are blocked until login.
- Reconnecting from the same IP address logs you in automatically.
- Passwords are stored as **SHA-256 hashes** in an embedded H2 database (`<datafolder>/auth/`) — never in plain text.
- Auth messages are configurable in `<datafolder>/auth/translation.yml`.

---

### 🌍 RTP (Random Teleport)

> **Platform:** Forge · NeoForge

Teleports the player to a random safe location.

| Command | Permission | Description                        |
|---------|------------|------------------------------------|
| `/rtp`  | —          | Teleport to a random safe location |

**Mechanics:**

- Asynchronous search: picks random coordinates, force-loads the chunk, scans for a safe non-liquid column, and pre-generates the surrounding chunks before teleporting.
- Rejects destinations near dangerous modded bosses/entities (configurable `hazard_namespaces` mod-ID blacklist).
- 10-second per-player cooldown; a global cap limits concurrent searches.

**Config** (`rtp.yml`):

```yaml
min_x: -100000
max_x: 100000
min_z: -100000
max_z: 100000
min_y: 30
max_y: 100
max_search_jobs: 1        # Max concurrent searches server-wide
max_retry_count: 32       # Attempts before giving up
hazard_namespaces: # Mod IDs whose entities make a spot unsafe
  - "mowziesmobs"
  - "cataclysm"
  - "bosses_of_mass_destruction"
  - "conjurer_illager"
  - "brutalbosses"
  - "create"
```

On Paper, `/rtpbypass <player>` (see Admin Commands) provides Essentials-backed random teleportation instead.

---

### 🏡 SetHome

> **Platform:** Paper · Forge · NeoForge

Personal named home locations that persist across sessions.

| Command                 | Permission       | Description                                 |
|-------------------------|------------------|---------------------------------------------|
| `/sethome <name>`       | `aspekt.sethome` | Save your current location under a new name |
| `/sethome <name> force` | `aspekt.sethome` | Overwrite the existing home of that name    |
| `/home <name>`          | `aspekt.home`    | Teleport to a saved home                    |
| `/delhome <name>`       | `aspekt.delhome` | Delete a saved home                         |

`/sethome <name>` refuses to replace a home that already exists — repeat the command with a
trailing `force` to overwrite it deliberately.

Tab completion lists your saved home names, and only for players who hold the matching permission.

**Config** (`sethome.yml`):

```yaml
max_homes: 1              # Server-wide default number of homes per player
```

Grant `aspekt.sethome.<count>` to raise the limit for a rank — for example `aspekt.sethome.5`
lets that group keep five homes. The highest such node a player holds wins over `max_homes`.
Overwriting an existing home is always allowed, even at the limit.

---

### ↔️ TPA (Teleport Request)

> **Platform:** Forge · NeoForge

Player-to-player teleport requests with an accept/deny workflow.

| Command             | Permission | Description                               |
|---------------------|------------|-------------------------------------------|
| `/tpa <player>`     | —          | Request to teleport to another player     |
| `/tpahere <player>` | —          | Request another player to teleport to you |
| `/tpaccept`         | —          | Accept all pending requests aimed at you  |
| `/tpadeny`          | —          | Deny all pending requests aimed at you    |
| `/tpacancel`        | —          | Cancel your own outgoing request          |

Requests expire automatically after **30 seconds**.

---

### 🌐 Online Simulator

> **Platform:** BungeeCord

Displays a plausible fake online player count in the server list ping.

- Generates a random count from time-of-day brackets (2–4 at night, up to 6–15 at prime time), refreshed every 30 seconds.
- Sets max players to `displayed + 5` so the server never appears full, and fills the hover sample with placeholder player names.

No commands or configuration.

---

## Admin Commands

| Command                                     | Platform             | Permission         | Description                                                                              |
|---------------------------------------------|----------------------|--------------------|------------------------------------------------------------------------------------------|
| `/aesreload`                                | Paper·Forge·NeoForge | `aspekt.reload`    | Reload all configuration files, start and stop modules by `modules.yml`                  |
| `/tellchat <* \| player> <message>`         | Paper                | `aspekt.tellchat`  | Send a raw message to one player or everyone (`*`)                                       |
| `/maxonline <count>`                        | Paper                | `aspekt.maxonline` | Set the server's max player count (until restart)                                        |
| `/atemframe [isVisible] [isFixed] [radius]` | Paper                | `aspekt.atemframe` | Bulk-set visibility/fixation of item frames within a radius (defaults: `false false 20`) |
| `/invclose <player>`                        | Paper                | —                  | Close another player's open inventory                                                    |
| `/rtpbypass <player>`                       | Paper                | `aspekt.rtpbypass` | Randomly teleport a player via EssentialsX (requires EssentialsX)                        |

---

## Localization

All player-facing messages live in `translations.yml` in the plugin data folder (Auth uses its own `auth/translation.yml`). Every player reads them in their client language. Defaults ship in Russian and **English**; Russian is the default language, read by the console and by every client language without a translation of its own. A message is either one string for every language or a map of language codes, and every string can be freely rewritten:

```yaml
command_error:
  no_permission:
    ru_ru: "&7[&#DBB72BAspeKt&7] &#db2c18У вас нет прав!"
    en_us: "&7[&#DBB72BAspeKt&7] &#db2c18You don't have permission!"
```

Messages support MiniMessage tags as well as legacy `&` color codes and `&#RRGGBB` hex.

---

## Building from Source

```bash
git clone https://github.com/Astra-Interactive/AspeKt.git
cd AspeKt
./gradlew shadowJar
```

Jars are named `AspeKt-<platform>-<version>.jar` and are output to the `jars/` directory (or `build/<platform>/plugins|mods/` if that folder exists).

---

## Support

- 🐛 Bug reports & feature requests → [GitHub Issues](https://github.com/Astra-Interactive/AspeKt/issues)
- 🌐 Community → [empireprojekt.ru](https://empireprojekt.ru)

---

## 💜 Support Us

If our projects help you, consider supporting their development.

<table>
<tr>
<td align="center" width="130">
<img src="https://cdn.simpleicons.org/bitcoin/F7931A" width="25" alt="BTC"/><br/>
<sub><b>Bitcoin</b></sub>
</td>
<td>

```text
bc1q9a8dr55jgfae0mhevw3vvczegjv0khfp0ngrnv
```

</td>
</tr>
<tr>
<td align="center" width="130">
<img src="https://cdn.simpleicons.org/ethereum/627EEA" width="25" alt="ETH"/><br/>
<sub><b>Ethereum</b></sub>
</td>
<td>

```text
0x0BaAeEA44Ce08c8DC139224ff57563695B30d423
```

</td>
</tr>
<tr>
<td align="center" width="130">
<img src="https://cdn.simpleicons.org/boosty/F15F2C" width="25" alt="Boosty"/><br/>
<sub><b>Boosty</b></sub>
</td>
<td align="center">
<a href="https://boosty.to/empireprojekt/donate">
<img width="70%" src="https://img.shields.io/badge/Donate-Boosty-F15F2C?style=for-the-badge&logo=boosty&logoColor=white" alt="Donate on Boosty"/>
</a>
</td>
</tr>
</table>
