# probe_se.py — testing a screen on real devices

The gate (`acceptance.yml`) answers "is the app still the app". It walks five paths and
judges them. It does not answer "does this screen work", and it does not touch screens
nobody wrote a check for.

`gate/probe_se.py` is that second question. It installs the APK, opens a screen, does the
things a person does on it, and records what happened with a screenshot at every step. It
is not a gate: it does not decide a ship, and a green probe is not a green gate.

## Running it

It runs inside the lanes harness, which already gives you one emulator per device profile:

```
git checkout -b lanes/<anything>            # the push trigger is the branch name
# edit gate/probe_se.py, commit, push
```

`lanes.yml` then builds the APK once and runs `gate/lane.py` on every lane in
`gate/lanes.json` — api34-pixel5, api29-pixel2, api35-pixel7, api34-small, api34-arabic,
api34-bigfont. On this branch `gate/lane.py` is a five-line shim that runs the probe.

Each lane uploads `lane-<name>-all-<run id>` holding `results/summary.md` and every
screenshot. `gh run download <run id> -D out` gets them all.

## What it needs to be pointed at a new screen

1. **A route that works.** Today the drawer on `feat/glass-skin` does not navigate
   (`DrawerRow` ignores its `route`), so the probe goes through the bottom bar's «المزيد»
   and then the screen's title. If that changes, `goto()` is the only thing to edit.
2. **Two anchors.** The text the screen owns and nothing else does — for expenses
   `إجمالي الشهر` and `أنواع المصروفات`, for supplies `مطلوب طلبه` and `الاستورات`. `goto()`
   only calls a screen reached when one of them is on the tree; a tap that changed *some*
   screen is not a success.
3. **The labels of the things you will press**, exactly as they appear: «+ مصروف جديد»,
   «حفظ», «امسح», «تعديل الصنف». `tap_label(..., exact=True)` matches the label exactly and
   taps the smallest node carrying it, because a card's text sits inside a big clickable row.
4. **A field label and a value** for anything typed: `type_into("المبلغ", "250")`. It taps
   the field, then `adb shell input text`. Latin digits only — `input text` cannot type
   `٣٥٠`, so the Arabic-keyboard path is covered by unit tests (`LocaleDigitsTest`), not here.

Then add a `rec(...)` per claim. Each one is one line in `summary.md` with a PASS/FAIL and
the reason, and the screenshots next to it are the evidence.

## What it cannot test, and says so

- **Arabic digits typed on a real keyboard.** `adb shell input text` cannot type them.
- **A number that must stay hidden from an assistant.** That needs an assistant account;
  the demo build has one doctor.
- **A failed read shown as a zero.** The demo build reads local data, so nothing can fail.
  That one belongs to the readonly build with the network cut, and the gate's own C20 checks.

## The bar test

`occlusion(tag)` scrolls the screen to its end and then asks whether anything of the
screen's own content sits inside the floating bar's band (`navBand` in `paths.json`).
That is the question "did the new bar land on top of content nobody made room for", and it
is answered from the tree plus a screenshot, not by eye.

## Findings it produced on 2026-12-25

| where | what |
|---|---|
| all six lanes | the drawer's rows close the drawer and do not navigate (`DrawerRow`, `onPick` with no route) — `30_drawer_open.png` / `31_after_drawer_expenses.png` |
| api34-pixel5 and friends | see `results/lanes/run-<id>.md` on the branch for the full table of the run |
