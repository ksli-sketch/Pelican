<h1 align="center">
	<img src="fastlane/metadata/android/en-US/images/icon.png" width="25%" /> <br>
	Pelican
</h1>

<h3 align="center">
	Pelican is a free and open source video/audio downloader using yt-dlp for Android 7.0 and above.
</h3>
<h4 align="center">
	Created by Akumaki
</h4>

## 💡 Features

### ⬇️ Downloading
- Download audio, video or run custom yt-dlp commands on the 1000+ websites yt-dlp supports
- Share a link to the app and download straight from the bottom card, no need to open the app
- Quick download mode to start instantly without waiting for data to load, plus an optional share menu entry that downloads right away
- Playlists and bulk downloads: edit every item separately or bulk edit type, format, path and filename template for all of them, sort by author, duration, title or date
- Feed a `.txt` file of links, playlists or search queries and the app processes them all
- Queue, schedule by date and time, and run multiple downloads at the same time, then search through what's queued
- Pause / resume, re-download failed or cancelled items with swipe gestures
- Observe sources: watch playlists and channels and automatically download new uploads, with optional sync
- Duplicate checking, failed data fetches are saved so you can retry them later
- Uploads to cloud providers (e.g. Nextcloud) when your download path is an external storage provider
- Android 16 live notifications for every running download
- Recently used download folders are remembered for quick access

### ✂️ Editing your files
- Cut videos by timestamps or chapters with unlimited cuts, and optionally merge the cuts into one file
- Crop videos right from the download card
- Split items into separate files by chapters
- Remove or mark SponsorBlock segments as chapters
- Embed subtitles, metadata, chapters and thumbnails
- Full metadata editor for audio and video: title, artist, album, album artist, track, disc, genre, composer and more, with autofill or the option to leave any tag out
- Replace clickbait YouTube titles with community titles from DeArrow
- Burn subtitles into the video
- Search lyrics from lrc.red, YouTube Music, KuGou, LRCLIB, Musixmatch and NetEase as plain, line-by-line or word-by-word synced, preview and adjust their timing, then embed them or save them as `.lrc`
- Compatible mode to re-encode into widely supported formats
- Filename templates with live preview, or simple subfolders by playlist, website or download type

### 🧑‍💻 For power users
- Full terminal with bash, where yt-dlp, Python, pip, FFmpeg and the other bundled tools are ready to use
- Command templates with syntax highlighting that you can back up and share. `--exec` commands can call the bundled tools (ffmpeg, python...) by name
- Cookies support: log in through the built-in browser and download private or premium content
- Generate YouTube PO tokens automatically with the built-in BGUtils or NewPipe WebView providers
- Choose NewPipe or yt-dlp as the data fetching extractor
- Python with curl-cffi bundled, plus JS runtimes (QuickJS, Deno, NodeJS) for website challenges
- Custom yt-dlp sources and automatic yt-dlp updates
- Optional background checks for package and yt-dlp updates (and for app updates, when the build has a release feed, see below)
- Install package updates with the system installer, Shizuku or an installer app of your choice
- Intents for automation with apps like Tasker

### 🎨 App
- Material 3 Expressive design with Material You theming and a customizable bottom navigation
- Incognito mode so no history or logs are saved
- Download logs, search history and a detailed download history with different card layouts
- Drag to select multiple items in lists
- Open results in an external video player
- Backup and restore almost everything, right from the welcome screen too, where you can also pick the app language
- Files manager to clear caches and leftovers

## 🧩 Plugin Support

Pelican orchestrates plugins so users can freely upgrade and downgrade components such as:
- Python
- JS Runtimes (NodeJS, Deno)
- FFmpeg
- Aria2c

By default the app uses the newer of the bundled and downloaded version of each package.
Packages can be installed from the updating section in the application.
A plugin package is only used when it is signed by the same key as the app, or by a trusted plugin publisher.

## 🛠️ Building

Requirements: JDK 17 or newer and the Android SDK (platform 36).

```
./gradlew assembleGithubDebug        # debug APKs in app/build/outputs/apk/github/debug
./gradlew testGithubDebugUnitTest    # unit tests
./gradlew lintGithubDebug            # Android lint
python3 -m unittest discover -s app/src/test/python
```

Release builds are signed with the key described in `keystore.properties` (see `app/build.gradle`).
App self-updates are off unless the build is given a GitHub API releases feed:

```
./gradlew assembleGithubRelease -PappReleasesUrl=<GitHub API releases URL of your repository>
```

## 🔑 Connect with third-party apps using the package name

The app's package name is "com.akumaki.pelican".

## 🤖 Connect with third-party apps using intents

You can use intents to push commands to the app to run downloads without user interaction.
Accepted variables:

<b>TYPE</b> -> it can be: audio,video,command <br/>
<b>BACKGROUND</b> -> it can be: true,false. If its true the app won't show the download card no matter what and run the download in the background <br/>

### An example of downloading an audio item in the background with Tasker
1. Create Send Intent task
2. Action: android.intent.action.SEND
3. Cat: Default
4. Mime Type: text/*
5. Extra: android.intent.extra.TEXT:url (instead of "url" write the URL of the video you want to download)
6. Extra: TYPE:audio
7. Extra: BACKGROUND:true

## 📄 License

Pelican is licensed under the GNU General Public License v3.0, see [LICENSE](LICENSE).

Pelican is a modified version of an existing GPL-3.0 licensed program. Modifications © 2026 Akumaki, released under the same license.
