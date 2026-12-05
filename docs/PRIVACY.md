# DirectMessage Privacy Policy

Last updated: 5 December 2026

DirectMessage (com.directmessage.app) is provided by ShrijiItServices Software developer. Privacy contact: [support@shrijiitservices.com](mailto:support@shrijiitservices.com).

## SMS, contacts and local storage

DirectMessage reads, receives, organizes, searches and sends SMS after you choose it as your default SMS app and grant permissions. Your carrier delivers outgoing SMS to the recipient. MMS attachments, group MMS and RCS are not supported.

SMS history is stored in Android's system message store. App-private storage contains preferences, aliases, labels, pins, stars, archives, spam flags, blocked senders, delivery records, pending incoming messages, scheduled sends and unsupported MMS notifications. Some records contain message content or phone numbers. Android protects local storage; your backup password does not encrypt the running app's database. Android automatic app-data backup and device transfer are excluded.

Optional Contacts permission enables recipient search and matching contact names. Address-book records are processed locally and are not uploaded as an address book or included in backups. A manually saved conversation alias may be included in an encrypted backup. SIM/phone permissions identify available lines and support your sending-SIM choice. Notification permission enables message alerts.

## Optional accounts and verification

Local SMS and file backups do not require an account. Firebase Authentication and Google sign-in process your email, optional profile name, provider identity and authentication requests. Google and Firebase manage authentication sessions. Account passwords and authentication tokens are excluded from SMS backups.

Firebase App Check and Google Play Integrity process app and device verification information to protect online features. Providers may receive network addresses and technical request metadata when you contact their services. See [Firebase privacy information](https://firebase.google.com/support/privacy) and [Google's Privacy Policy](https://policies.google.com/privacy).

## Encrypted file and cloud backups

Requested backups include eligible SMS bodies, numbers, dates, SIM references, app preferences, saved aliases, organization flags and blocked senders. Backups exclude account credentials, address-book records, MMS/RCS content, process-only drafts and scheduled-send jobs. Data is compressed and encrypted on your phone using AES-256-GCM with a separate password-derived key, fresh salt and nonce. Password derivation uses PBKDF2-HMAC-SHA256 with 600,000 iterations.

Your selected document provider receives an encrypted file and applies its own policy. Firebase Cloud Firestore stores encrypted cloud chunks and operational metadata: account identifier, backup size, digest, chunk count and timestamps. Automatic phone backups additionally store a phone-model label and randomly generated backup-installation identifier to distinguish backup sources.

Your backup password is not uploaded. A forgotten backup password cannot be recovered by resetting your account password. Backup encryption does not hide account identity, size or timestamps from the service operator.

Backups can be manual or, if enabled, scheduled daily or weekly to your selected folder or cloud account. Android controls when background jobs run. Automatic backup stores a locally encrypted copy of the backup password protected by Android Keystore. Disabling it removes the saved password and cancels scheduled jobs, but does not delete existing copies. Signing out disables automatic cloud backup on that phone.

Manual and per-phone automatic cloud backups have separate sources. A completed upload attempts to remove the previous copy for that source; interruptions and cleanup failures can leave older or incomplete records. Cloud backups have no automatic time-based expiry. Automatic file backup attempts to retain the last seven files tracked by its current configuration; failures or reconfiguration may leave additional files. You control exported files through the relevant storage provider.

## Optional AI assistance

Cloud AI is off by default. When you explicitly request a summary or reply suggestion, selected recent conversation text is sent to Google Gemini through Firebase AI Logic. You can inspect the request text in the AI assistance screen before submitting it. Sender aliases, phone numbers, dates and SIM metadata are not added separately, but message bodies may contain personal information.

Local filters attempt to remove OTPs, verification, password and financial messages. They cannot identify every sensitive detail. Review the text and avoid submitting information you do not want Google to process. DirectMessage does not upload the entire inbox for an AI request. Replies are editable drafts; sending always requires your separate action.

Unused results remain in process memory and are excluded from backups. Sent suggestions become ordinary SMS. Cancellation or disabling AI cannot recall text already submitted. Backup encryption does not hide AI input from its provider. Provider data-use and retention conditions depend on the selected Gemini service, billing tier and monitoring settings. Read [Firebase privacy and security information](https://firebase.google.com/support/privacy) and [Gemini API terms](https://ai.google.dev/gemini-api/terms). We do not promise zero retention or no model-improvement use under every provider tier.

## Notifications, headset and watch

Notifications are generic unless sender/message previews are enabled. Previews may reveal sensitive content, including OTPs, on your phone or paired watch. Android and your watch companion control additional lock-screen behavior.

Optional headset readout announces the sender. Reading a message requires your action and an unlocked phone. DirectMessage selects an installed offline text-to-speech voice; that engine has its own policy. Temporary speech audio is deleted after completion/stop; crash leftovers are removed on the next readout or uninstall.

The optional watch inbox sends bounded recent message previews, sender names and dates through Google Play services' authenticated wearable connection, which may use Bluetooth or Google's relay network. It requires phone-side opt-in. The watch keeps inbox responses in foreground memory and clears them on pause/exit or local expiry. A disconnected watch may temporarily retain received previews. Voice input and mirroring are controlled by companion/input software and may use separate services. Watch replies prepare a phone draft for review; sending requires the phone's Send action.

## Clipboard, sharing and recipients

Copy places the selected message body on Android's clipboard. Share gives it to the app you select. Forward creates an editable draft. DirectMessage does not add sender names, numbers or dates to these bodies automatically. Message bodies can contain private information; Android, recipient apps, carriers and recipients control their subsequent handling.

## Retention, deletion and your choices

You can revoke permissions, disable optional features, stop automatic backups and sign out. This stops future use, but does not recall information already transmitted. SMS remains in Android's system store until you delete it. Uninstalling removes app-private data but not system SMS, exported files, your account or cloud backups.

To request deletion of your DirectMessage account and associated cloud data, follow [account and data deletion instructions](delete-account.html) or email support@shrijiitservices.com from your account email address. Support verifies ownership and manually handles the request. We aim to complete verified requests within 30 days and will explain necessary delays or legally required retention, including the reason and period. Deletion covers the Firebase Authentication account and associated cloud records, encrypted backup chunks, source pointers and metadata, including old/incomplete copies. It is not an instant automated deletion.

Account deletion does not delete your Google account, SMS or contacts on your phone, messages held by recipients/carriers or exported files held by you or other storage providers. Disable automatic cloud backups on all devices before requesting deletion. Deleted cloud backups cannot be recovered. Previously submitted AI text is subject to provider retention practices and is not automatically recalled by account deletion.

Contact us for access, correction, deletion or other rights available under applicable law. Support correspondence is used to resolve requests and retained only as needed for that purpose and applicable legal obligations.

## Security, providers and policy updates

We use Android access controls, authenticated cloud access, encrypted backups and encrypted online transport. No system is completely secure. We do not sell personal data. No advertising or analytics SDK is configured in the app. Providers such as Google/Firebase, your carrier, document provider, speech engine and apps you choose to share with have their own policies and may process data outside your country.

We may update this policy as DirectMessage changes. The date above identifies this version. Review updated disclosures before using changed features. Developer: ShrijiItServices Software developer. Contact: [support@shrijiitservices.com](mailto:support@shrijiitservices.com).
