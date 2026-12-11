# AS-MUSIC setup and release notes

## Included in this source archive

- Android app label and application ID: `AS-MUSIC` / `com.asmusic.player`.
- Visible Android, TV, and Wear OS resource strings updated to AS-MUSIC where present.
- Free-project positioning: no subscriptions, no premium tier, and no Google Play Billing integration.
- In-app Support page placeholder; personal UPI ID and QR payment image have been removed from this archive.
- New downloads use `Music/AS-MUSIC`; the old `Music/BitChord` folder remains readable.
- Automatic update checks are disabled until the owner supplies the AS-MUSIC GitHub Releases API URL. The TV build uses the `AS-MUSIC-TV-` release asset prefix. Listen Together and addon authentication server defaults are blank, so those optional features remain inactive until AS-MUSIC configures its own services.
- Account credentials use Keystore-backed storage. If Keystore storage is unavailable, the app uses memory-only credentials rather than a plaintext disk fallback.
- Last.fm private API secret is no longer embedded in Android/TV BuildConfig.
- Original GPL-3.0 licence and third-party notices are retained.

## What the project owner still needs to do

1. Build the project and test it on a real Android phone (including Android 10).
2. Before public release, review the online music-source terms and obtain rights/permissions where required. A working source integration does not prove permission to redistribute music.
3. Create the GitHub repository and upload the corresponding source code, licence notices, and release files in accordance with GPL-3.0.
4. Create the project website separately when ready; the in-app donation page is a placeholder until the website and donation destination exist.
5. Create and protect a release signing key before distributing a stable APK. Never upload the keystore or passwords to GitHub.
6. Confirm the final public project name, GitHub URL, website URL, and donation recipient details before adding them to the app.

## Important limitations

- This archive has not been build-verified. A source edit is not proof that the APK compiles or works.
- There is no AS-MUSIC-owned account backend, central analytics service, subscription system, or artist-upload platform in this version.
- Google/YouTube, Spotify, Discord, Last.fm, ListenBrainz, and other optional integrations are third-party integrations, not AS-MUSIC accounts. Secure storage changes do not replace their sign-in flows.
- The release ProGuard configuration still intentionally disables obfuscation. Obfuscation is not a substitute for secure storage or server-side protection; changing it should be done only with release testing because some inherited components use reflection.
