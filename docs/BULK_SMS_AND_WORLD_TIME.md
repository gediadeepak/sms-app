# DirectMessage 0.12: selection, branding and world time

## Select, read and delete SMS

- Inbox: long-press a conversation, or use **Inbox actions → Select conversations**. Tap rows or checkboxes to add/remove conversations.
- **Select all** includes matching conversations beyond the loaded 50-row page. The current folder, search and SIM filter determine the scope. Business groups expand into individual conversations during selection.
- **Mark as read** applies to selected conversations. **Inbox actions → Mark all as read** applies across the current filtered view, including unloaded pages. A SIM filter limits changes to that subscription's SMS.
- Inside a conversation, long-press a message or use its **Message actions → Select** option. Tap other messages to build a selection. **Select all** includes older messages beyond the loaded history page. Copy, share and forward remain available in the normal message menu, with a single-message Delete action too.
- Delete first prepares exact provider IDs and shows an SMS/conversation count. Confirm explicitly to permanently remove those SMS from Android's system provider. There is no delete undo/trash in this release; retain a portable encrypted backup if needed.
- New messages arriving after the confirmation snapshot are excluded. Draft, queued and currently sending provider rows are excluded. MMS and scheduled-send jobs are not deleted or cancelled. Received-message notifications are reconciled against the remaining unread SMS after the operation.
- Default-SMS role and permissions are checked before each provider mutation batch. IDs are bound as arguments in batches of 200. A partial provider failure reports the changed count and reloads authoritative data; it never automatically retries deletion.
- Selection and confirmation IDs are transient view-model state, not saved into backups or resumed automatically after process death. More than 100,000 selected items require a narrower operation.

## DirectMessage splash and logo

The old splash GIF contained a baked-in Sandesh wordmark. It is removed from the Android resources. The splash now animates the existing transparent hand-and-winged-envelope mark with native Compose scale, fade and gentle lift, plus a native **DirectMessage** wordmark. Artwork and text follow the selected theme and Android animation scale. The original static mark contains no embedded old brand name and is preserved without bitmap changes. Release-only device-verification text is also branded DirectMessage.

Internal source namespaces, database/backup format identifiers and compatible Wear message paths retain their existing identifiers. Those are not display names or alternate Firebase projects.

## Navi Mumbai and London watch face

Open phone **Settings → Smartwatch → Watch face designer → Navi Mumbai + London face**, or choose **World time: India & London** in the watch's designer. Save and Apply using the existing watch-gallery workflow. Both phone and watch need the matching updated package/signing identity before transferring the new style.

The dual-panel digital layout is inspired by the supplied reference, with DirectMessage branding and real clock/battery data. The larger lower panel shows **Navi Mumbai, India** using `Asia/Kolkata`. The upper panel shows **London, UK** using `Europe/London`, switching automatically between GMT and BST. Each city has its own date, so midnight crossings are accurate. The existing 12/24-hour, date, battery, seconds and color controls remain supported. Ambient mode shows both cities in white on black, without seconds.

No weather, heart rate, water-resistance or alarm claims are simulated from the reference photo. The face uses native Canvas and the watch's clock/time-zone data; it requires no account, SMS access or internet request to show the two times.

Native Android Canvas previews with fixed synthetic clock/battery values:

![Active India and London face](previews/world-time-active.png)
![Ambient India and London face](previews/world-time-ambient.png)

## Validation and physical-device checks

Automated coverage includes SMS batch-size/ID validation, actual SQLite mutation predicates against isolated fixtures, late-arrival protection, thread anchors, draft/queued/sending exclusions, London winter/summer offsets and the March/October 2026 DST transitions. Existing paging/send-queue tests remain part of the workflow. No validation command reads or deletes a real phone's SMS.

The read-only API-36 emulator fixture passed a 205-row Android SMS-provider delete, late-arrival preservation, read/seen updates, receipt cleanup, thread/SIM-scope checks and provider-draft exclusion. It creates/deletes only its own tracked synthetic IDs and never calls SmsManager. All 36 style/color renders stayed within their preview bounds; the new active and ambient renders were visually inspected. A single-SIM emulator does not replace real dual-SIM testing.

Before broad release, test on a disposable SMS dataset: select fewer/all/more than 50 conversations, search/SIM/folder scopes, partial selection, cancelling delete, deleting the last message, incoming SMS while confirmation is open, notification clearing, draft preservation and role revocation. Test native face rendering/Apply and ambient behaviour on the Sony watch. Build and pure-policy test success alone do not establish OEM provider behaviour or real-watch rendering.
