# gate — 817581ba5ed5c7eb679482bc6d8608de0f882a3c

RUN 53089866952  commit 817581ba5ed5  written 2027-01-01T04:43:28Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 26 PASS, 2 FAIL, 2 not applicable

## red

- S21 no_fixed_colour_ignores_the_dark_palette — these keep their light-mode colour in the dark theme: app/src/main/java/com/drbadr/myclinic/ui/skins/BoldInkSkin.kt:17 0xFFF2F2EC; app/src/main/java/com/drbadr/myclinic/ui/skins/BoldInkSkin.kt:18 0xFFFFFFFF; app/src/main/java/com/drbadr/myclinic/ui/skins/BoldInkSkin.kt:19 0xFFEDEDE4; app/src/main/ja
- S23 dark_tab_ink_is_the_palette_gold — the open tab keeps its light-mode gold in the dark: the palette's gold is not used for the tab ink
