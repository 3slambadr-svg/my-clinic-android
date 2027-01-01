# gate — 05c5f54c40151c178566203d33755a58d5fc1bc9

RUN 53211180674  commit 05c5f54c4015  written 2027-01-01T22:51:37Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 872 tests, 11 failed, 0 skipped, 144 result files
- device tests: not measured — no device lane ran in this run
- static gates: 32 PASS, 2 FAIL, 2 not applicable

## red

- S17 assistant_reach_is_gated — SettingsPage.kt:197 MedicinesCard is composed for every account
- S35 cross_file_visibility_is_sound — 1 an internal declaration exposing a private type
- unit com.drbadr.myclinic.MembershipSnapshotTest.a_perm_turned_on_in_the_snapshot_unlocks_the_screen_now
- unit com.drbadr.myclinic.MoreScreenPermissionTest.onlyNotificationsIsOpenToEveryone
- unit com.drbadr.myclinic.MoreScreenPermissionTest.anAccountWithNoKeysStillSeesNotifications
- unit com.drbadr.myclinic.MoreScreenPermissionTest.assistantKeepsTheOpenScreens
- unit com.drbadr.myclinic.MoreScreenPermissionTest.assistantSeesOnlyWhatHeCanOpen
- unit com.drbadr.myclinic.PermForRouteTest.everyScreenThatNeedsAPermissionNamesIt
- unit com.drbadr.myclinic.QrDrawerPermTest.an_assistant_with_qr_and_no_settings_reaches_the_qr_screen
- unit com.drbadr.myclinic.SkinCatalogTest.shapesArePositive
- unit com.drbadr.myclinic.SkinCatalogTest.everySkinHasItsOwnPalette
- unit com.drbadr.myclinic.ThemesContractTest.theSevenRequestedThemesAreInTheCatalogAndTheOldFourAreOut
- unit com.drbadr.myclinic.ThemesContractTest.numbersStayInTheirRange
