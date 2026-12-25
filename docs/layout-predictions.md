# Layout predictions, written before the run

What I expect the Arabic / extreme-layout suite to report, with the number I expect, so the
first lane run can be read against a prediction instead of being taken on faith. Every line
says how it was worked out. A prediction that turns out wrong is as useful as a test that
fails: it means my reading of the code was wrong somewhere, and the log will say where.

Sources: `ui/Shell.kt` (header, drawer, bottom pill), `ui/Screens.kt` (home queue, patients
list), `ui/patients/PatientScreen.kt` (file header), `ui/bookings/BookingsScreen.kt`,
`ui/PaymentsScreen.kt`, `core/Fmt.kt`, `app/build.gradle.kts`, `gradle/libs.versions.toml`.

Sizes used: `api34-*` pixel_5 = 1080x2340 @440dpi = **393x851dp**; `api34-small` Nexus 4 =
768x1280 @320dpi = **384x640dp**. Bottom pill width = `min(screenW - 28dp, 340dp)` = 340dp on
both, so one tab cell = `(340 - 12) / 5` = **65.6dp**.

## P1 — the five tab labels at font scale 2.0: 3 of 5 cut

`TS.navLabel = 10.2sp`, drawn with `maxLines = 1` and no ellipsis (`Shell.kt` ~385).

- At 1.0: 10.2sp, «الرئيسية» ≈ 8 glyphs x 0.5em x 10.2 ≈ 41dp in a 65.6dp cell → fits, all five.
- At 2.0: 20.4sp → «الرئيسية», «الحجوزات», «التقارير» (8 glyphs each) ≈ **82dp in 65.6dp**, so
  cut by ~16dp (20%).
- «المرضى» and «المزيد» are 6 glyphs ≈ 61dp: they fit with ~4dp to spare, so within the ±5dp
  error of this estimate — either outcome is consistent with the code.

Expect `bottomBarLabelsAreWholeAtFontScale2` to **FAIL** on the three 8-glyph labels, and
`sweep-tab_*` sidecars to show the same on every screen.

## P2 — the drawer at 384x640dp: taller than the viewport, but reachable

`DrawerBody` has `verticalScroll` (commit 5540ff0), inside a `ModalDrawerSheet` that is
`fillMaxHeight`, so the scroll has a bounded parent. Row height = 8dp outer + 26dp inner
padding + max(icon 23dp, 16.5sp label).

- At 1.0: 11 nav rows x 57dp = 627dp, plus name row 42dp, plus spacers/divider 17dp, plus
  night / «اقفل الآن» / «خروج» 3 x 49dp = 147dp, plus column padding 28dp → **≈ 861dp**.
- At 1.3: rows 63dp → 693dp; the rest scales → **≈ 951dp**.
- Viewport: 640dp minus status bar and gesture bar ≈ **568–616dp**.

So the readability review's "about 790dp in 616dp" is the right order and a little low
(I get 830–880dp at 1.0); the "so they cannot be reached" part should be **wrong** —
`reachRow` should find «اقفل الآن» and «خروج» after one or two swipes. `DrawerReachTest`
prints `span=Xdp viewport=Ydp` for both scales, so the number stops being an estimate.

## P3 — the long name in today's queue: no clipping, a very tall row instead

`Screens.kt` ~257 draws `Text(b.patientName)` with no `maxLines` in a `Column(Modifier.weight(1f))`,
so it wraps rather than truncates.

- 44 Arabic glyphs at 14sp ≈ 0.5em x 14 x 44 = **308dp** of text. The name column on a 393dp
  screen is roughly 393 - 28 padding - 6 time - 6 spacing - ~60 status pill - ~50 button -
  ~40 two icons ≈ **200dp**. So **2 lines at 1.0**, and at 2.0 the same text is ~616dp in a
  ~180dp column → **4 lines**.

Expect the queue check to **PASS** on clipping, and the finding to be row height (about 56dp
at 1.0, about 150dp at 2.0) and the status pill/«وصل» button being squeezed, not a cut name.

## P4 — the patients list at 2.0: the balance is the thing at risk

`Screens.kt` ~573: `Row(SpaceBetween) { Column { Text(name, titleMedium); Text(phone) }; Text(balance) }`.
The name `Column` has no weight, so the name is measured first and the balance gets what is
left.

At 2.0 the 44-glyph name is ~616dp wide against ~340dp of row, so it wraps to 4–5 lines and
the balance («مسدد» / «عليه 1,234,567 ج.م») is left with a few dp or none. Expect either an
`OFFSCREEN` line for the balance or a row where the balance is unreadable — the screenshot
decides which.

## P5 — the patient file header: the clearest failure

`ui/patients/PatientScreen.kt` ~179: `Text(p.name, maxLines = 1, overflow = Ellipsis)` between
«واتساب» and «تعديل الفلوس» buttons.

- At 1.0 on 393dp: name gets ≈ 393 - 20 padding - 70 back - 70 «واتساب» - 95 «تعديل الفلوس»
  ≈ **140dp**; 44 glyphs need 390dp → about **15 of 44 characters** and an ellipsis.
- At 2.0: ≈ **70dp** → about **7 characters**.

Expect `patientFileHoldsTheNameAndTheFifteenDigitPhone` to **FAIL at both scales**, and the
screenshot to show a file that cannot name its own patient.

## P6 — formats and bidi: expected to pass

`Fmt.money(1234567.0)` = `1,234,567 ج.م`; `Fmt.date` = `dd/MM/yyyy` with `Locale.US`;
`Fmt.time` = `h:mm` + «ص/م». In an RTL paragraph the currency run follows the digits
logically, so it is drawn to the **left** of them: `currencyX < firstDigitX`.

- `sevenDigitMoneyKeepsItsCurrencyOnTheLeft`: **PASS**, «1,234,567 ج.م» ≈ 11 glyphs x 7dp =
  77dp in the payments row, no clipping.
- `theBookingDialogShowsTheDateAsNumbersAndTheTimeAsTwelveHour`: **PASS**
  (`التاريخ: 25/12/2026`, `الوقت: 4:00 م`).
- `theFiveTabsStartAtTheRightEdge`: **PASS** (`الرئيسية` rightmost).

If any of these three fails, the fault is in my reading of `Fmt`/the layout direction, not in
the app — that is exactly the kind of prediction worth having written down.

## P7 — the last row under the bottom pill: expected to pass after 4b0c618

`1748a42` made the bar an overlay and the settings tester found the last row under it; 4b0c618
added one spacer equal to the bar height under the content. So after that commit:

- `settingsLastRowIsNotUnderTheBarAtFont1`: **PASS**, last row ending ≈ 88–100dp above the
  window bottom.
- At 2.0 the spacer is a fixed dp and does not scale, so the margin is the same in dp while
  the rows are taller: still expected **PASS**, but this is the one to watch — if it fails,
  the spacer needs to be a multiple of the bar height, not a constant.
- Notifications and the error log: same fix, expected **PASS**; less certain, because I have
  not read how those two screens end their lists.

## P8 — overlaps in the middle of the screen at 2.0: expected none

The sweep excludes the top 9% and the bottom 14% of the window, because the header and the
pill are overlays and content really does pass under them; that exclusion would otherwise
report the same false overlap on every long list. Inside the middle band I expect **zero**
overlaps. If the run reports one, it is real and worth a picture.

## P9 — volume of `TRUNCATED` lines at 2.0

Expect **15–40 per screen**, almost all of them one-line labels with `maxLines = 1` and
`softWrap = false` (buttons, status pills, the money tiles). Those are recorded, not failed:
the suite only fails on them where the brief says the word must be readable (the five tabs,
the patient's name in the file). The count per screen is in `TEXTS screen=… truncated=N`.

## What the run must come back with

`layout-report.log` (one line per claim: `TEXTS`, `TRUNCATED`, `OFFSCREEN`, `OVERLAP`, `BIDI`,
`DRAWER`, `INSET`, `LAYOUTCHECK`) and `layout-shots/` — one PNG per screen per scale named
`<screen>-f<scale>-<WxH>dp.png`, each with a `.json` sidecar listing every text with its pixel
bounds, so the readability review can measure contrast on these exact pictures instead of
rendering its own.
