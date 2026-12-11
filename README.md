# AS-MUSIC

AS-MUSIC is a free Android music player project based on the GPL-3.0-licensed BitChord 1.10.1 source. This repository is a modified derivative; original copyright notices, the GPL-3.0 licence, and third-party notices must remain available.

> **Project status:** Source code only. This archive has not been built or tested as a release APK. Features that depend on third-party services may change or stop working, and their use must follow the relevant service terms and music rights.

## Project goals

- Keep AS-MUSIC free to use.
- No subscriptions or paid membership.
- Optional UPI donations are available in the app and do not unlock features.
- Distribute source code and releases through GitHub; a project website may be added separately.
- Prioritise local music playback and a clear, privacy-conscious app experience.

## Features present in the source

The project includes code for:

- Local music library scanning and playback.
- Online source integrations, including YouTube Music and JioSaavn integrations.
- Search, albums, artists, playlists, favourites, and listening history.
- Background playback, media notifications, and playback controls.
- Lyrics and synced lyrics from multiple providers.
- Audio caching and download/offline playback functionality.
- Equalizer integration, playback speed, sleep timer, crossfade, and Automix (Beta).
- Spotify library/account integration, Discord Rich Presence, and Last.fm/ListenBrainz scrobbling.
- Optional source modules/addons, Listen Together, Android TV, and Wear OS components.

**Important:** A feature being present in source code does not guarantee that its service is currently available, that every configuration works, or that AS-MUSIC has permission to redistribute the service's music. Local playback is the safest starting point for testing and public demonstrations.

## Android compatibility and project identifiers

- Android application ID: `com.asmusic.player`
- Minimum Android SDK: 26 (Android 8.0); Android 10 is above the declared minimum.
- App source namespace remains `com.music.bitchord` for compatibility with the inherited source tree. This is an internal code namespace, not the public app name.
- Java 17 is required by the Gradle build configuration.

## Building

A successful build has **not** yet been verified for this modified source archive. Build using a computer or a configured Android build environment with Android SDK, Java 17, and the required native build tools installed.

Typical project commands:

```bash
./gradlew tasks
./gradlew assembleProdDebug
```

A release build may be unsigned until a release signing key is configured locally. Do not commit `keystore.properties`, keystore files, signing passwords, API secrets, or personal credentials to a public repository.

## Privacy and credentials

- Account credentials are intended to use Android Keystore-backed encrypted storage.
- If secure storage is unavailable, the account credential store uses memory-only storage rather than writing credentials to plaintext files. In that case, sign-in state may not survive an app process restart.
- Last.fm's private API secret is no longer injected into the Android or TV app `BuildConfig`. A user-provided Last.fm secret, if used, is stored as an account setting and must remain protected.
- Never put private API secrets in APKs: values embedded in an APK can be extracted.
- This project does not include an AS-MUSIC-owned user-account backend or central usage analytics service.
- In-app update checks are intentionally inactive until the owner configures the official AS-MUSIC GitHub Releases URL. The Settings footer no longer links to the original upstream maintainer pages.
- Listen Together and addon authentication no longer default to servers operated by the original upstream maintainer; these optional services need AS-MUSIC-owned/configured infrastructure to work.

## Music rights and third-party services

AS-MUSIC does not grant rights to music accessed through third-party sources. Before publicly distributing the app with online streaming features, review the applicable service terms and obtain any required permissions or licences. Only distribute music you own or are authorised to distribute. Do not assume that an open-source app licence also licenses the music catalogue.

## Donations

AS-MUSIC is intended to remain free. The in-app donation page currently displays a placeholder; no UPI ID, personal QR code, or payment flow is included in this source version. Donation details can be added to the official project website later. Donations must remain voluntary.

## Licence and attribution

This derivative project remains under **GNU General Public License v3.0 (GPL-3.0)**. See [`LICENSE`](LICENSE) and [`ADDITIONAL.md`](ADDITIONAL.md). Preserve upstream copyright and attribution notices. If you distribute modified binaries, comply with GPL-3.0 requirements for providing the corresponding source code and licence notices. Some bundled components have their own licences; review their notices before redistribution.

The original upstream project was BitChord 1.10.1 by its original authors. AS-MUSIC is an independent derivative and is not affiliated with or endorsed by the upstream authors, Google, YouTube, Spotify, JioSaavn, Discord, Last.fm, or ListenBrainz.

## Contributing and reporting issues

Please use GitHub Issues for reproducible bugs and feature suggestions once the public repository is created. Do not post passwords, session cookies, API secrets, personal payment details, or private account data in an issue.
