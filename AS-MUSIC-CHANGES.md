# Changes in this AS-MUSIC source pass

- Updated visible Android, TV, and Wear OS resource branding from BitChord to AS-MUSIC.
- Updated app theme resource names to AS-MUSIC.
- Replaced the old upstream-branded root README with AS-MUSIC project documentation.
- Updated setup notes for the GitHub-first, free, donation-optional plan.
- Added SECURITY.md guidance for handling reports and secrets.
- Removed the temporary personal UPI ID, QR payment flow, and QR image from the app; the Support page now shows a website-coming-later placeholder.
- Changed new music downloads to the `Music/AS-MUSIC` folder while continuing to recognise the previous `Music/BitChord` folder.
- Disabled automatic update checks against the original upstream BitChord repository until the owner configures their own GitHub Releases URL; removed inherited maintainer links from the app Settings footer.
- Removed default URLs for the original upstream Listen Together and addon-auth servers; new party invites use the app custom scheme until an AS-MUSIC website/server exists.
- Updated TV/Wear OS app labels, replay/lyrics share branding, download folder naming, and app update APK prefixes.
- Changed account credential storage to avoid plaintext disk fallback; if Keystore is unavailable, account credentials remain memory-only.
- Changed addon authentication credential stores to secure-only storage and disabled addon authentication when secure storage is unavailable.
- Removed Last.fm private API secret injection into Android/TV BuildConfig and removed the default secret fallback in app settings.
- Kept the inherited package namespace and third-party integration code to avoid risky package-wide refactoring.

Not performed: APK build, emulator/device testing, full OAuth/login redesign, complete source-wide rename of internal identifiers, music-rights verification, or a full security audit.
