# offline harness — my-clinic-android (feat/glass-skin)

Runs the app's REAL offline code (core/Outbox.kt, core/FirestoreRepo.kt, core/Model.kt,
unmodified copies in real/) on the JVM, with a fake Firestore you control.

    real/    copies of the three app sources at commit b58200a (feat/glass-skin)
    stubs/   android.content / androidx.work / firebase / BuildConfig stand-ins
             (FakeServer.set() validates value types the way Firestore does and
              throws on org.json.JSONArray, which is what the real SDK does)
    src/     main.kt — scenarios A..N, one printed block each

## Run

    curl -sSLO https://github.com/JetBrains/kotlin/releases/download/v2.0.21/kotlin-compiler-2.0.21.zip
    unzip -q kotlin-compiler-2.0.21.zip
    curl -sSLO https://repo1.maven.org/maven2/org/json/json/20240303/json-20240303.jar
    curl -sSLO https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-coroutines-core-jvm/1.8.1/kotlinx-coroutines-core-jvm-1.8.1.jar
    JAVA_OPTS=-Xmx640m kotlinc/bin/kotlinc -nowarn -cp json-20240303.jar:kotlinx-coroutines-core-jvm-1.8.1.jar \
        -d out.jar stubs/*.kt src/main.kt real/*.kt
    java -cp out.jar:json-20240303.jar:kotlinx-coroutines-core-jvm-1.8.1.jar:kotlinc/lib/kotlin-stdlib.jar harness.MainKt

## What each scenario shows

A  two writes to one document collapse in the queue (earlier payload lost)
B  booking created offline + status change online  -> cloud doc keeps only the status fields
C  payment deleted offline                           -> nothing queued, record comes back
D  visit with items queued                            -> payload is a JSONArray, replay retries forever
E  entry sealed to another uid                        -> skipped forever
F  queued write + app restart                         -> row reads ACKED while the queue still holds it
G  cold start, no net, cold cache                     -> loadAll fails, all lists empty, no UI reads isLoaded/lastError
H  write while Firestore keeps it pending             -> app queue stays 0
I  online write                                       -> receipt says QUEUED, row says ACKED
J  patient-file delete offline                        -> screen clears, cloud intact, queue 0
K  booking deleted on the web + offline status change -> ghost doc {status,doneAt,updatedBy,updatedAt}
L  queued payment + loadAll online                    -> record disappears from the screen, queue keeps it
M  replay order + second replay                       -> order kept, no duplicates
N  readonly build                                     -> every write throws ReadOnlyWriteRefused, queue 0
V  a voided payment                                   -> not money anywhere: out of «محصّل النهاردة», out of both
   statements, the cloud keeps the amount and who voided it, and the card equals the statement's last row
T  a visit paid in two parts (200 then 300)           -> two payment documents, no conflict, the visit
   settles to 0. The write side cannot tell a part payment from a double write, so it must not merge them
U  the back key                                       -> one decision: an open form owns the press (the screen
   must not move under it), then the drawer, then the trail, then Home, then exit
Q  a change from another client reaches the open screen -> listener opens, payment arrives,
   a booking deleted on the page leaves, queued work survives the snapshot, no duplicates
Y  background closes the listeners and the return reconciles the window -> every
   registration inactive while paused, nothing redraws, the row deleted while away is
   gone on return, and a booking outside the window is never pruned from the screen

Not covered (needs a device): screens, lock screen, boot UI.

## Cross-front-end block (W1..W6, X)

The clinic runs a web page (`3slambadr-svg/clinic-app`) and this app on one Firestore project.
Every fixture in the W block is a document written EXACTLY the way `app.js` writes it, and the
expected value is what that page's own code answers - `cross/web-oracle.js` fetches the pinned
`app.js` (commit + sha256 in the script), loads it in a sandbox and calls `patientBalance`,
`recDiscount`, `fuEveryOf`, `patientName`, `fmtTime` directly. The page is never modified and
init() never runs, so nothing touches the network or a database.

`X` is the sequence he would actually live through - booking, visit, payment, discount,
follow-up, follow-up removed - and asserts the balance, the debt and the per-visit paid figure
agree at each step.

Needs `node` on PATH (the runner has it). If node is missing the block fails loudly: a check
that did not run is not a pass.

`real/Money.kt` is the fifth file in `real/`; the workflow's refresh loop copies four. The
block's first assertion fails if that copy is not byte-identical to `core/Money.kt`, so the
harness can never measure yesterday's arithmetic.

## الكتابة المتزامنة (src/concurrency.kt)

`harness.concurrency.ConcurrencyKt` بيدوس على نفس الكود الحقيقي من زاوية تانية: **جهازين
على نفس المستند**. السيناريوهات R1..R5 (الترحيل) وP1..P3 (الدفعة) بتطبع سطور
`CONC|name|got|want|PASS`، وأي FAIL بيوقّف الـCI.

    kotlinc -cp json-20240303.jar:kotlinx-coroutines-core-jvm-1.8.1.jar -d conc.jar \
        stubs/*.kt real/*.kt src/concurrency.kt
    java -cp conc.jar:json-20240303.jar:kotlinx-coroutines-core-jvm-1.8.1.jar:kotlinc/lib/kotlin-stdlib.jar \
        harness.concurrency.ConcurrencyKt

الفيك بيقرا الحالة الحقيقية وقت الـtransaction وبيكتب بعد البلوك، فالجهاز التاني بيقرا
اللي الأول كتبه — وده الوضع اللي حارس «قارن-ثم-اكتب» لازم ينجح فيه. التعارض اللحظي
(كتابتين في نفس المللي ثانية) مش ممثّل هنا؛ اللي بيمنعه هو الـtransaction نفسه في فايرستور.
