<div align="center">

<img src="app/src/main/res/drawable/app_logo.jpg" alt="Open Movies" width="96" />

# OpenMovies (Android TV)

**An open-source Android TV streaming & discovery app built with Jetpack Compose for TV.**

[![Latest Release](https://img.shields.io/github/v/release/edsel77/open-movies?style=flat-square&logo=github)](https://github.com/edsel77/open-movies/releases)
[![Build Status](https://img.shields.io/github/actions/workflow/status/edsel77/open-movies/release.yml?style=flat-square&logo=githubactions&label=release)](https://github.com/edsel77/open-movies/actions/workflows/release.yml)
[![Platform](https://img.shields.io/badge/Platform-Android%20TV-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9%2B-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-blue?style=flat-square)](https://developer.android.com/about/versions/nougat)

[Download Latest APK](https://github.com/edsel77/open-movies/releases/latest) · [Report Bug](https://github.com/edsel77/open-movies/issues) · [Request Feature](https://github.com/edsel77/open-movies/issues)

</div>

---

## ✨ Features

- **Android TV Native UI** — Designed for D-pad navigation with Jetpack Compose for TV & Material 3.
- **Discover & Browse** — Explore trending, popular, and categorized movies and TV shows.
- **Streaming Services** — Filter content by streaming provider.
- **Fast Search** — Search across movies and TV shows.
- **Built-in Media Player** — Powered by AndroidX Media3 (ExoPlayer) with HLS support.
- **Auto-Update via GitHub Releases** — Installed apps automatically check for new releases and prompt to download & install updates.

---

## 📸 Screenshots

| | |
| :---: | :---: |
| ![Screenshot 1](screenshots/screenshot-1.png) | ![Screenshot 2](screenshots/screenshot-2.png) |
| ![Screenshot 3](screenshots/screenshot-3.png) | ![Screenshot 4](screenshots/screenshot-4.png) |

---

## 📥 Installation

1. Download the latest `app-release.apk` from the [Releases](https://github.com/edsel77/open-movies/releases/latest) page.
2. Transfer or sideload the APK onto your Android TV device.
3. Open **Open Movies**. Whenever a new version is published on GitHub Releases, the app will notify you and let you update in-app.

---

## 🛠️ Tech Stack

| Layer | Technology |
| --- | --- |
| **UI** | Jetpack Compose, Compose for TV (`androidx.tv:tv-material`), Material 3 |
| **Navigation** | Navigation Compose |
| **Networking** | Retrofit 2, OkHttp 4, Gson |
| **Image Loading** | Coil Compose |
| **Media Playback** | AndroidX Media3 (ExoPlayer + HLS) |
| **CI/CD** | GitHub Actions |

---

## 🧑‍💻 Building from Source

### Prerequisites

- **JDK 17**
- **Android SDK 35** (Android Studio recommended)
- A **TMDB API key** from [themoviedb.org](https://www.themoviedb.org/settings/api)

### Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/edsel77/open-movies.git
   cd open-movies
   ```

2. Add your TMDB API key to `local.properties` (this file is gitignored):
   ```properties
   TMDB_API_KEY=your_tmdb_api_key_here
   ```

3. Build the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 🚀 Automated Releases (CI/CD)

Pushing a version tag (e.g. `v1.0.0`) triggers [`.github/workflows/release.yml`](.github/workflows/release.yml) to build, sign, and publish `app-release.apk` to GitHub Releases.

### Required Repository Secrets

Configure these under **Settings → Secrets and variables → Actions → Repository secrets**:

| Secret | Description |
| --- | --- |
| `TMDB_API_KEY` | Your TMDB API key |
| `KEYSTORE_BASE64` | Base64-encoded `.jks` release keystore |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias inside the keystore |
| `KEY_PASSWORD` | Key password |

---

## 🤝 Contributing

Contributions, issues, and feature requests are welcome! Feel free to open an [issue](https://github.com/edsel77/open-movies/issues) or submit a pull request.
