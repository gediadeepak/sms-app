# DirectMessage

Current branding/package migration: **DirectMessage**, **`com.directmessage.app`**. Firebase project **`directmessage-90cca`** is configured; see [registration and migration steps](docs/DIRECTMESSAGE_MIGRATION.md).

Native Kotlin/Jetpack Compose SMS app, with an HTML design prototype kept as a reference.

## Open and build

Open the repository root in Android Studio, let Gradle sync, select **app**, and run on an Android phone (API 24+).

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug :app:assembleRelease :app:bundleRelease :core:test :app:lintDebug :app:lintRelease
```

Pinned toolchain: Gradle 9.6.0, AGP 9.5.2, Kotlin 2.4.21, Compose BOM 2025.08.01, Android SDK 37 and Build Tools 36.0.0. The SDK path belongs in ignored `local.properties`; Android Studio creates this per machine. The installed Android Studio JDK can run the build.

Outputs:

- Installable debug APK: `app/build/outputs/apk/debug/app-debug.apk`.
- Optimized release APK: `app/build/outputs/apk/release/app-release-unsigned.apk` when no signing key is configured.
- Release bundle: `app/build/outputs/bundle/release/app-release.aab` (unsigned without a configured key).

Release signing uses environment variables; see [release preparation](docs/RELEASE.md). Never publish a debug-signed build.

## What is implemented

- Multi-select conversations/messages, Select all beyond the loaded page, mark selected/all as read, and confirmed SMS deletion. See [bulk actions and world time](docs/BULK_SMS_AND_WORLD_TIME.md).
- A native theme-aware DirectMessage splash, and a dual-city watch face for Navi Mumbai and London with UK daylight-saving support.

- Full-screen **Settings** from the left navigation drawer, with expandable sections for account/backup, appearance, SIM cards, reply ideas, notifications, spam, headset readout and app information. Account, backup, blocked senders and headset options use pages with Back navigation.

- Android default-SMS role onboarding, followed by SMS/SIM permission requests.
- Real SMS inbox from Android's system SMS provider, including unread state and per-message subscription IDs.
- Actual active SIM/eSIM detection. **Settings → SIM cards → Default sending SIM** supports a specific active SIM or **Ask every time**. The composer always shows the selected line. With multiple SIMs and no default, choose before every send. A removed saved SIM never silently falls back to another line.
- Real subscription-specific multipart SMS submission, persistent per-part result tracking, incoming SMS persistence and notifications. “Delivered” requires carrier delivery reports; it is never simulated. No automatic retries.
- Notification permission is requested once after SMS setup on Android 13+. If blocked, an inbox warning and Settings show whether permission, app notifications or the Messages channel need enabling. Settings includes a local test alert. Obscured/background conversations are not automatically marked read.
- Recoverable **Spam** folder, manual **Move to Spam**, sender blocking and **Settings → Spam & blocked senders → Blocked senders**. Blocked/spam SMS remains in Android's store and is silent inside Sandesh. Restore/unblock brings conversations back; calls and other apps are unaffected. No automatic AI spam classifier is included.
- Optional **Settings → Headset readout** on Android 9+: choose an audio device, enable sender-only announcements, then use **Read message** in a notification or the message's speaker button for its body. Uses an installed offline TTS voice, a Stop control and route/disconnection checks. Headset settings are device-specific and excluded from backups. See [spam and headset guide](docs/SPAM_AND_HEADSET.md).
- SQLite app database for starred/archived flags, aliases, send-part receipts and pending incoming SMS. Actual SMS remains in Android's system store.
- Six saved themes: **Blue & white** (default), **Green & white**, **Black & white**, **Purple & white**, **Rose & white**, and **Amber & white**.
- A theme-tinted, transparent winged-envelope-and-hand logo, adaptive launcher icon and the supplied flying GIF as the splash. The supporting hand, envelope and animated wordmark are preserved. Playback follows Android's animation-duration setting.
- Search, unread/starred/archived folders, drafts during the current app process, external `sms:`/`smsto:` compose intents and optional on-device draft tidying.
- Optional Firebase email registration/login, email verification, password-reset emails and Google sign-in integration. Version 0.3.1 includes the supplied web OAuth client configuration; provider enablement and signing fingerprints still need to match the installed build. See [Firebase setup](docs/FIREBASE_SETUP.md).
- Password-encrypted file export/restore without an account, plus encrypted Firestore backup/restore for verified accounts. Restores merge SMS, skip existing messages and never send restored messages. Backups include thread flags, aliases and appearance; they exclude MMS, drafts, credentials and send jobs.

- Optional Firebase AI Logic conversation summaries and reply drafts, with independent settings, a preview before sharing, sensitive-message heuristics and local request limits. Generated replies never send automatically; existing drafts are preserved. App Check uses the debug provider locally and Play Integrity in release. AI settings/results are excluded from backups; restore disables AI.

- Message actions: long-press a bubble or tap its menu to **Copy**, **Forward** or **Share**. Paste respects the composer cursor/selection. Forwarding opens a recipient picker and prepares an editable draft; only the normal Send button transmits SMS.
- **Lazy loading:** 50 conversation previews initially, then 50 more near the inbox end. Threads load the latest 50 messages and fetch older pages as you scroll up. Search includes unloaded older text. See [paging behaviour and device checks](docs/PAGING.md).
- **Settings → Smartwatch** adds opt-in Sony SmartWatch 3 notification actions: Mark read and Draft reply for phone review. Sender/body previews are separately optional and also affect phone notifications. Includes a mirroring test alert. These actions work without installing the separate watch app; see [notification setup and tests](docs/SMARTWATCH.md).
- The separate **Sandesh mini watch inbox** (`wear` module) adds a launcher icon, ten recent conversations, five-message previews, Refresh and Open on phone on Sony SmartWatch 3 / API 23. It needs the matching phone app and a separate watch-inbox opt-in. See [watch APK setup](docs/WATCH_APP.md).
- **Watch face designer** on phone and watch creates, saves and applies retro LCD, dual-panel retro, digital, analog and minimal clocks with six colors and a low-power ambient display. See [face controls and first-time application](docs/WATCH_FACES.md).
- **Scheduled SMS & Undo** keeps the chosen SIM, provides a ten-second hold and a cancellable queue. **Pins and business groups** organize conversations while preserving original threads and paged loading.
- **Automatic encrypted backups** support daily/weekly folders or separate cloud copies per phone, with last-backup status and a cloud restore-source picker. Development-device verification help explains Firebase registration on another phone. See [SMS features, backup setup and test limits](docs/SMS_FEATURES.md).
- **AI reply** drafts directly in the conversation composer from recent eligible history, with tone controls and alternatives. Existing text is preserved; typing during generation prevents automatic insertion. Summaries and full text previews remain available.

## First launch

1. Read the SMS-only limitations on setup before changing your default app.
2. Choose Sandesh as the default SMS app, then grant SMS and phone-state access.
3. In Settings, enable notifications and choose a default sending SIM or Ask every time.
4. Choose your appearance. **Settings → Account** opens the account overview, with separate login, registration and password-reset pages. **Settings → Backup & restore** opens separate file and cloud backup pages. Cloud sign-in returns to the cloud page after a verified login. **Settings → AI assistance** enables optional Gemini summaries and editable reply suggestions. AI starts off; generation shares only previewable, filtered text from the selected conversation. See [AI setup](docs/AI_SETUP.md) for App Check and provider configuration.

No seeded conversations are loaded by the Android app. Version 0.11.0 changes the phone and watch application ID to **com.directmessage.app**. It installs separately from earlier com.sandesh.app and com.gediadeepak.smsapp builds and does not inherit their private settings. Export an encrypted file backup before removing an old installation; disable its automatic backups and configure backup schedules again in the new app. Install the matching new package on both phone and watch. Android's system SMS history remains available after granting access. Uninstalling Sandesh removes app metadata, but does not delete SMS held by Android's system SMS provider.

## Important current limits

**This is a release candidate for physical-device testing, not a certified production release.** The build and unit tests do not establish carrier delivery or OEM behaviour.

- **SMS only. MMS attachment downloading/display, group MMS and RCS are not implemented.** Making Sandesh default can affect those features. MMS notification PDUs are retained and an explicit unsupported-MMS notification/banner is shown; attachments are not retrieved. Keep your previous messaging app installed.
- Backups are manual and limited to 16 MiB of uncompressed data / 100,000 SMS messages. Keep the independent backup password safe: account password reset cannot recover it. Cloud backup requires Firebase console setup and private Firestore rules before use. Android automatic app backup/device transfer stays excluded. Local SQLite storage is protected by Android, not by the backup password.
- Contacts access is optional. Grant it from the inbox, new-message page or Settings to show matched names and search recipients. Unknown or ambiguous senders keep their number; aliases remain available. Contact data stays local and is excluded from SMS backup and AI input metadata.
- Cloud AI requires owner-side Firebase AI Logic, App Check and billing/quota setup. It is opt-in, may be inaccurate and processes the selected text with Google. Filtering is heuristic, not a privacy guarantee. Draft tidying remains on-device text rules.
- Unknown/removed historical subscriptions show **Unknown SIM** rather than an invented line.
- Telecom's “respond via message” service posts a review notification and opens a draft; it does not send silently. Notifications must be enabled for this flow.
- Inbox and history use provider-backed pages. Large-inbox performance and vendor SMS-provider query compatibility still need physical-device testing. The header reports loaded conversations, not a global total.

See the [physical-device test plan](docs/DEVICE_TEST_PLAN.md), [privacy notes](docs/PRIVACY.md), and [branding and asset prompt](docs/BRANDING.md).

## Architecture

- `app/.../telephony`: role/permission checks, provider integration, selected-subscription sending, receiving and result notifications.
- `app/.../data`: SQLite metadata and pending receipts; private settings.
- `app/.../account`: Firebase Authentication, Credential Manager and account/backup state.
- `app/.../backup`: validated SMS snapshots, non-destructive provider restore and encrypted Firestore chunks.
- `app/.../ui`: Compose screens, six themes, branding and splash.
- `SandeshViewModel`: inbox state, drafts, provider observation and background work.
- `core`: Android-independent domain models, SIM selection and multipart-status rules, authenticated backup encryption, AI context filtering, request binding rules and unit tests. Currently Kotlin/JVM, not KMP/iOS yet.

## HTML reference

Open `index.html` in a browser, or run `node server.cjs` and visit http://127.0.0.1:4173. This **browser prototype still uses fictional messages and simulated sending**. It has no access to your phone. The native Android app is the actual SMS implementation.
