# The Android OAuth client the Drive backup needs

The app reaches Drive with `Identity.getAuthorizationClient(...).authorize()` and the
`drive.file` scope (`core/DriveAuth.kt`). Google matches an Android client by **two**
values together:

| value | what it must be for the build the doctor installs |
|---|---|
| package name | `com.drbadr.myclinic.clinic` |
| signing certificate | `F6:B3:D7:6E:0C:FD:F5:9D:39:A9:FB:A7:C1:B4:BA:4E:BC:80:F0:C4` (SHA-1) |

Both were read out of the APK he is running (`clinic-2026-12-29-58936871.apk`), not out
of a document: the package from its `AndroidManifest.xml`, the certificate from the DER
in its APK Signature Scheme v2 block. The same SHA-256
(`58:85:DB:C0:93:90:70:FF:F9:98:D2:FF:CA:6F:FB:38:0C:13:0D:58:FE:76:5C:BA:91:D6:99:6C:8F:B4:5F:16`)
is what `.github/signing-pin.txt` pins, and `S28` in `gate/static_checks.py` fails any APK
that is signed by another key. So the key cannot drift silently; a build that changes it
turns the gate red before it can reach his phone.

The registration reported on 29/12 (`com.drbadr.clinic` with SHA-1
`9E:42:CD:55:C6:85:2A:D4:CB:B7:25:B6:E7:A8:9D:EB:71:D7:7E:69`) belongs to neither this
build nor this repository: `com.drbadr.clinic` appears nowhere in the tree, and the
fingerprint is not the one that signs the APK he installed.

## What is left, and why it needs him

Creating or editing the client happens in his Google Cloud project, signed in as his
account. That is the one step an agent cannot take without him. In the console, in the
project that already holds the clinic (`clinic-app-8a117`):

1. **APIs & Services → Credentials.** Look for an **Android** OAuth client whose package
   is `com.drbadr.myclinic.clinic`.
2. If it exists with another fingerprint, add this SHA-1 to it. If it does not exist,
   **Create credentials → OAuth client ID → Android**, name it `My clinic (clinic)`, and
   enter the package and the SHA-1 above.
3. **OAuth consent screen → Scopes:** `.../auth/drive.file` must be listed. **APIs &
   Services → Library:** Google Drive API enabled.

No client ID or secret is pasted into the app for this: an Android client is identified
by the package and the certificate, so the console entry alone is what makes
`authorize()` answer with a token.

## After the tap

The next build must still carry the same certificate — check it before sending, because a
build signed by another key cannot reach Drive no matter what the console says:

    python3 gate/signing_fingerprint.py /downloads/<the next>.apk --expect .github/signing-pin.txt

If Drive still refuses after the console step, the app says why on the card instead of
looking broken: `DriveAuth` records the Google status code and `DriveFailure` turns it
into one sentence — code 10 is exactly "this build is not registered with Google", and
the local export/import keeps working while Drive does not.

## Why the link dropped every hour (found and fixed 1/1, 2027)

The doctor's report: «درايف كل شوية يفصل في النسخه الجديده». It was not Google.

`Identity.getAuthorizationClient().authorize()` hands back an **access token**, not a
refresh token, and Google keeps the grant: calling `authorize()` again returns a fresh
token with no screen. `DriveAuth` stores that token for 55 minutes
(`TOKEN_LIFE_MS`) and refreshes it silently in `renew()`.

`renew()` decided whether to ask Google with `if (rawToken(c) != null) return true` —
and `rawToken()` returns whatever is in `SecretVault`, **expired or not**. So from
minute 56 onward every call to `renew()` returned "done" without contacting Google,
`accessToken()` kept returning `null` (it does check the expiry), and:

* the 12-hour `BackupWorker` recorded «درايف مش متوصل» and skipped the upload,
* the settings card said «صلاحية Drive انتهت — اضغط لإعادة الربط»,
* the only way back was the doctor pressing the button, once an hour.

The fix: the guard asks for a **valid** token (`DriveTokenLife.needsFreshToken`), the
worker refreshes through `DriveAuth.ensure()` before it uploads, a 401 from Drive
invalidates the token and retries once with a new one, and the app refreshes on session
start instead of only when the Backup settings screen is opened.

No console step is needed for this: the client, the scope and the consent are unchanged,
and a build that carries the same signing key keeps the stored grant.
