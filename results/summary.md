# gate — b9d33fd96ea0871eba1e9c43d05bae7cf54ac65f

RUN 53219983156  commit b9d33fd96ea0  written 2027-01-02T00:10:10Z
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
