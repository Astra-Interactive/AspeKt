# AspeKt conventions

The project's own decisions. On these points this file wins over the shared documents in `.claude/docs`.

## No crash at runtime

The plugin must not crash at runtime. Check a value where it enters (config, saved file, command, event), return the
failure, log it once with what was wrong, and keep the rest working.

Creating a class with wrong values never throws. Production code, `init` blocks of models included, has no `require`,
`requireNotNull`, `check`, `checkNotNull`, `error("...")`, `!!` or `throw`. The one exception is the exception type
that a command framework expects from a converter or executor.

This replaces two permissions of the shared documents:

- `.claude/docs/architecture/arch-domain.kt.md`, first point: a type checks its invariant in an `init` block of
  `require`, `requireNotNull`, `check` and `checkNotNull` calls.
- `.claude/docs/lint/error-handling.kt.md`, "Choosing the failure type": a programmer error or broken invariant
  throws.

## Threads and delays

Run server-thread work and every delay on Kotlin coroutines, in place of the Bukkit scheduler (`Runnable`,
`BukkitRunnable`, `runTaskLater`, `runTaskTimer`). Use the scopes and dispatchers of `CoreModule`
(`modules/core/api`): `mainScope`, `ioScope`, `unconfinedScope` and `dispatchers`. On Bukkit,
`dispatchers.Main` is the server thread.

## Constants

Declare a constant in the `companion object` of the class that uses it, not at the top level of a file.

## Permissions

A feature gives permissions through LuckPerms, behind an interface of its module, so that LuckPerms types stay in
the implementation.

## Bukkit events

Receive an event with AstraLibs `flowEvent` on the Bukkit main dispatcher (`dispatchers.Main`, which
`CoreModule.mainScope` uses), not with an `@EventHandler` method.

- Catch failures per event: an exception that escapes ends the collection.
- A handler that cancels or changes the event follows `flowEvent` with no operator that has a buffer of its own
  (`merge`, `buffer`, `flowOn`, `shareIn`), because a buffered event can reach the handler too late.
- Such a handler does not suspend before it cancels or changes the event. An event of the same flow that the
  collector fires itself, or that arrives while the collector is suspended (after the cancel too), waits in a queue
  and is handled when it can no longer be cancelled.

`.claude/docs/lint/no-callbacks.kt.md` asks for a plain `Listener` for a handler that cancels or changes an
event. The project decision applies here: such a handler uses `flowEvent` too.

## State shared by all players

Keep it in one shared object: for example, one boss bar for the whole server rather than one per player.

## Configuration

Make a feature's behaviour, texts and limits configurable through config files.
