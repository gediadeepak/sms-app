# DirectMessage privacy publication and deletion operations

Public identity: **ShrijiItServices Software developer**. Support/privacy mailbox: **support@shrijiitservices.com**. Never use the mailbox administration URL as the support link.

Run `node tools/Build-LegalSite.cjs` after changing policy text. The sources are PRIVACY.md and legal/support.md and legal/delete-account.md. Generated responsive HTML has no third-party scripts, fonts, forms, cookies or analytics.

Publish GitHub Pages from main, /docs, with .nojekyll. Expected URLs (verify HTTP success before using them in Play):

- Privacy: https://gediadeepak.github.io/sms-app/site/privacy.html
- Support: https://gediadeepak.github.io/sms-app/site/support.html
- Account/data deletion: https://gediadeepak.github.io/sms-app/site/delete-account.html

Enter the privacy URL in Play Console's Privacy policy field and the deletion URL in Data safety's account-deletion questions. The new app links require an updated APK/AAB. Data safety must cover Auth, cloud backup metadata, AI submissions and device verification; do not claim no data collection just because SMS is local by default. Check actual Gemini tier/monitoring and provider terms before launch. No public-release approval is implied by these pages.

## Manual deletion service — owner responsibilities

The app links to a public email-request path, not automated deletion. Google allows an in-app link to an external deletion resource: https://support.google.com/googleplay/android-developer/answer/13327111. The mailbox must be monitored, requests must actually be fulfilled, and ownership must be verified. The published target is 30 days after verification. Do not request passwords, OTPs, debug tokens, or SMS content. Reply to the verified account email and keep only the necessary request audit record. Explain any legally necessary exception and retention period.

For each verified request:

1. Ask the user to disable automatic cloud backups on every device. Confirm full-account deletion versus cloud-only deletion and advise that it is irreversible.
2. In the correct Firebase project, identify the account by verified email and record its UID privately. For full deletion, disable the Auth user and revoke sessions before cleanup. Do not delete a matching email from another project or another user's data. Keep it disabled if cleanup fails and retry; never claim completion early.
3. Recursively remove the entire Firestore document `sandesh_accounts/{uid}` and ALL descendants: `state` source pointers, `backups` records, and every `chunks` subcollection, including orphaned/incomplete uploads. This internal legacy collection name is intentional. Deleting the parent document alone does NOT remove subcollections. Use an admin-authorized recursive deletion tool scoped to that exact verified UID, after reviewing the target; never run a broad collection deletion. The client SDK cannot complete admin cleanup.
4. For full-account deletion, delete the Firebase Authentication user after cloud cleanup. For cloud-only requests, preserve the Auth account and remove all backup sources. Recheck for any in-flight uploads before confirming completion.
5. Check associated support/provider records, apply applicable deletion/retention obligations, and confirm what was removed and what remains. Retain no unnecessary copy of cloud data or user credentials. Local Android SMS, exported files, recipients' copies and the user's Google account are outside this operation.

Before production, exercise this process using a disposable account with multiple manual/automatic sources and deliberately interrupted uploads. Verify that no Firestore descendants remain and that a deleted Auth account cannot sign in with its old session. No real user's data was deleted while preparing this guide.
