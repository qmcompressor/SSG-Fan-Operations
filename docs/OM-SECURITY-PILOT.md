# SSG OM V1.0.0 experimental security pilot

**Branch:** om-next-secure (isolated from main and om-next). **Package:** com.ssg.fanoperations.next.
**Production baseline:** 2705300ba973f6cf33f79302225456c947574073.
**Experimental rollback baseline:** cb206025350b8ed5bc287b0ee023e95c51129444.
Do not merge or deploy to production until the remaining authentication, API, device QA and data-security gates are passed.

## Changes
- Native Home, Refresh, Browser, Clear sessions controls; local corporate portal retained with original logo and six module cards.
- Single bundled modules.json registry verified against existing portal. Both native navigation and home use this registry; unknown deployment IDs are rejected in-app.
- Local assets use AndroidX WebViewAssetLoader (HTTPS origin); no unrestricted file access, network cleartext, mixed content, JS bridge or release debugging. Explicit cloud and device-transfer backup exclusions cover Android 12+; older versions disable backup. Reject SSL errors and retain Google disclosures.
- Third-party cookies remain enabled to preserve GAS iframe/session compatibility. This requires actual module and privacy testing; module scripts may store sensitive data independently. No claim of complete MASVS compliance.
- File chooser permits content URIs only, on a registered module while active. File/Photo upload compatibility requires actual device testing. Authenticated download and Google sign-in use an explicit external browser fallback; no cookie injection or credential forwarding.
- Local clear sessions deletes this app's cookies, web storage, cached data and history. It does **not** revoke server sessions: sign out of individual modules first. Browser sessions are independent.
- Central KPIs display Data unavailable until approved authenticated APIs exist. No new database writes or production deployments.
- Date display uses Asia/Dhaka dd-MMM-yyyy. Production module UI/source/database unchanged.
- CI performs unit tests, lint, static registry/manifest checks, limited secret-pattern/file-history scanning, dependency inventory and debug test APK signing verification; pins GitHub Actions to observed commit SHAs, uses minimum workflow permissions.
- No payment, third-party service account, credentials or production changes created.

## QA and performance
Static checks and standalone JVM policy compilation can run with Python 3 / Java 17+.
`python3 scripts/verify_experimental.py`
`gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --no-daemon`
Review the Actions run and actual reports; a successful build is not a mobile functional test.
Device installation, Android 24–35 screen/device compatibility, module login and logout (including disabled users and expiry), all module operations, file picker, photo upload, downloads, browser fallback, network recovery, cache clearing, and delayed/sandboxed Google redirects require a staging device and authorized test accounts.
No startup-time, loading time, APK size, or memory improvement is claimed without measurements from the same device/network against the existing build.

## Signing
The automatic artifact is DEBUG ONLY and not intended for company deployment. Existing debug installs may be signed by a different certificate; uninstalling removes local app data, so sign out first and verify server-stored records before uninstalling.
Create/use one persistent **experimental** release key in Android Studio or keytool on a trusted company device. Never use a chat message or GitHub commit to share passwords or private keys.
In GitHub repository settings configure protected environment `ssg-om-next-signing` (restrict deployment to om-next-secure and require designated reviewer if supported). Set environment secrets ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD. Base64 is an encoding, not encryption; keep the local keystore offline/encrypted with redundancy and securely retain the alias and recovery credentials. Never commit keystore files.
Run Build Android APK on this branch with signed_test_release=true. CI builds, aligns, signs, verifies package/version/signature, checks the debuggable flag and produces SHA256SUMS.txt. The artifact is still an experimental signed APK, not a production release.
Existing production package remains com.ssg.fanoperations and requires its own matching production signing certificate and approval.
Reference: https://developer.android.com/studio/publish/app-signing
https://developer.android.com/tools/apksigner
https://developer.android.com/privacy-and-security/risks/webview-unsafe-file-inclusion

## Remaining release blockers
1. Provision a company-authorized authentication provider in a free-tier/staging project. Supabase is a candidate due to Auth plus PostgreSQL row-level security and an admin backend; confirm account, actual cost, region, data processing approval and quotas first. Firebase is also a valid candidate.
2. Implement real employee-ID mapping, email/password verification, server-side approvals and roles, scoped session tokens, password recovery, protected admin operations, audit and account revocation. No dummy common login.
3. Obtain authorized source access to all six live Apps Script backends and isolated staging deployments. Audit user authorization, avoid exporting credentials, and preserve current data schemas. Only backend access control can enforce module permissions against direct URLs.
4. Implement secure read-only KPI APIs with business-logic and filter verification. Use unavailable/error state when not configured; no fake production numbers.
5. Test each module on isolated data, session revocation, guest restrictions, SSO pilot, file upload/download and server authorization. Do not enable SSO without separate backend approval.
6. After verified tests, configure persistent signing secret and test signed installation/update compatibility. Production deployment requires explicit approval.
7. Perform dependency and secret-history scanning with authorized access; public repository status is not a guarantee that its contents are safe to publish. Registry endpoints are public identifiers, not credentials.

## Rollback
Keep main and om-next unchanged. Use the original experimental branch for rollback. Do not reset or force-push main. For the experimental branch, revert the security pilot commit if necessary after reviewing failures. A package downgrade/update may require uninstalling due to signing compatibility.
