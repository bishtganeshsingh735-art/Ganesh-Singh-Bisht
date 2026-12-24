# GBL Pahadi Music

Project repository: [Ganesh-Singh-Bisht](https://github.com/bishtganeshsingh735-art/Ganesh-Singh-Bisht)

Official Android app for GBL Ganesh Singh Bisht—Kumauni Pahadi folk music, bhakti songs, music videos, and streaming links. It presents an artist profile, music/video sections, and outbound links to YouTube, Spotify, JioSaavn, Apple Music, and Amazon Music. Links open with Android's `ACTION_VIEW`; configured release URLs open the specific original streaming page. There is no purchasing flow.

## Build

Open this directory in Android Studio with JDK 17 and Android SDK 35 installed, or run `gradle :app:assembleDebug` with Gradle 8.9 or newer.

The GitHub Actions workflow at `.github/workflows/android-debug.yml` installs JDK 17, Android SDK 35, and Gradle 8.9 on a hosted Ubuntu runner. It builds and smoke-tests APK installation and launch on an Android 35 emulator. It runs on pushes, pull requests, and manual dispatches, but uploads `app-debug.apk` only for `main` pushes or manual runs on `main`; pull-request builds do not publish installable artifacts. The workflow pins third-party actions to immutable commit SHAs.

## Add verified releases

Edit `app/src/main/java/com/gblpahadimusic/ArtistCatalog.kt`:

- Add each release to `releases` with its real title and any verified service URLs in `platformUrls`. Services without a verified direct URL search for the artist and release title.
- Add official videos to `videos`, using their YouTube URLs.
- Set `youtubeChannelUrl` when the artist's official channel URL is known.

Until release URLs are configured, platform shortcuts search for the artist name rather than implying an unverified direct release link.
