# real/ is refreshed by CI

The four files in `real/` are copies of `app/src/main/java/com/drbadr/myclinic/core/`
taken at `b58200a`. The CI job overwrites them with the branch's current sources
before compiling, so the scenarios always measure today's code, not the copy.

If the refreshed sources stop compiling against `stubs/`, the job fails on purpose:
that means the stubs no longer match the app and the findings would be about old code.
Fix the stubs; do not fall back to the committed copies.

## The ten files the harness does not compile without

`e6c0f9a` is not only an androidTest tweak, whatever its subject line says. It adds
ten files under `offline-harness/` (+1276 lines): `real/Identity.kt`,
`real/EventFeed.kt`, `real/Diag.kt`, `real/BackupWorker.kt`, `real/ReminderWorker.kt`,
`real/Reminders.kt`, `real/SyncWorker.kt`, and the stubs `reminders.kt`, `tasks.kt`,
`workers.kt`.

Without them the compile stops at `src/main.kt` with 129 `error:` lines, every one of
them an unresolved reference — `IdentityState`, `EventFeed`, `ClinicDoc` — because the
file that declares the type is simply not there. The first error is the cause, not a
cascade, and it is in `main.kt` only because that is where the types are used.

That is `offline-harness #97` on `17eaffb`: red, and nothing else on that head was
wrong. `#99` on `b210663` and `#100` on `617a58c` are green with the ten files present.

If someone is cleaning up test churn and reaches for `e6c0f9a` because it looks like a
layout-test tweak: it also carries the harness. Reverting it turns the harness red on a
head nobody suspects.

The refresh loop still copies six of the thirteen files in `real/`. The other seven are
the committed copies and they do not get refreshed, so they can drift from `core/`
without the job noticing.
