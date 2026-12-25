# money harness — the clinic app's money rules, run on the JVM

Runs the app's **real** `core/Money.kt` and `core/Model.kt` (compiled straight from
`app/src/main/java`, not a copy) with a fake Firestore, and prints one block per
check. Every number in the output came out of the app's own code.

    cd offline-harness
    K=/path/to/kotlinc/bin/kotlinc
    J=json-20240303.jar                       # org.json
    C=kotlinx-coroutines-core-jvm-1.8.1.jar
    APP=../app/src/main/java/com/drbadr/myclinic/core
    $K -nowarn -cp $J:$C -d /tmp/money.jar stubs/*.kt money/MoneyMain.kt \
        $APP/Model.kt $APP/Money.kt $APP/Fmt.kt $APP/FirestoreRepo.kt $APP/Outbox.kt
    java -Dfile.encoding=UTF-8 -cp /tmp/money.jar:$J:$C:$K/../lib/kotlin-stdlib.jar \
        harness.money.MoneyMainKt

Each check asserts **what SPEC.md §5 says**, so `[FAIL]` is a measured gap between
the app and the spec, and the block prints the numbers that produced it.
`out.txt` is the run on branch `feat/glass-skin` + the money fixes, 25/12/2026:
**24 checks, 0 FAIL**. Before the fixes the same file printed 14 FAIL out of 20 —
that run is quoted in the message that reported them, and the checks are the
regression suite for every one of those findings.

| id | question |
|---|---|
| M-01 | a payment of zero |
| M-02 | a payment of 0.50 |
| M-03 | a payment of a negative number |
| M-04 | an absurd amount, and the Long overflow past it |
| M-05 | a discount larger than the visit price (both stored shapes) |
| M-06 | the same discount as `CheckoutDialog` writes it |
| M-07 | a discount plus an open follow-up |
| M-08 | a follow-up whose due date passed and nobody closed it |
| M-09 | the overdue counter (SPEC M6: starts at the close day) |
| M-10 | the same payment recorded twice (booking + patient file) |
| M-11 | two payments in the same millisecond (id collision) |
| M-12 | «خلص الحساب» with a service, without one, partly paid |
| M-13 | rounding: 100 small payments; Money.text vs Fmt.money |
| M-14 | a total that should be zero |
| M-15 | an assistant's zero-price visit, later priced by the doctor |
| M-16 | a payment carrying `visitId` spread over the oldest visit |
| M-17 | the statement's last balance vs the card balance (M12) |
| M-18 | the four home numbers against the records under them |
| M-19 | what the real repo accepts as a payment |
| M-20 | two devices check the same booking out, one with no network |
| M-21 | the report's period totals and payment-method buckets |
| M-22 | period boundaries, and a reversed period |
| M-23 | «تعديل الفلوس»: a 500 visit edited to 450 |
| M-24 | an over-discount on the visit plus a separate discount row |

Not covered here: the screens themselves (Compose), which need a device. Those
belong in `app/src/androidTest`.
