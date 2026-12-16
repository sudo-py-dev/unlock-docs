# Unlock Docs

Cross-platform password recovery for **your own** encrypted ZIP archives and Microsoft Office documents. Built with Kotlin Multiplatform and Compose Multiplatform by [sudopydev](https://github.com/sudo-py-dev).

![Main screen](docs/screenshots/liquid-glass/after-main.png)

## Platforms

| Platform | Status |
| --- | --- |
| Android | Supported (API 26+) |
| Windows | Supported (MSI) |
| Linux | Supported (DEB) |
| macOS | Not packaged in current releases |

## Look

Liquid glass UI — translucent surfaces, soft radii, and a neutral light/dark theme.

| Main | Settings | Language menu |
| --- | --- | --- |
| ![Main](docs/screenshots/liquid-glass/after-main.png) | ![Settings](docs/screenshots/liquid-glass/after-settings.png) | ![Dropdown](docs/screenshots/liquid-glass/after-dropdown-open.png) |

Light mode:

| Main | Settings |
| --- | --- |
| ![Main light](docs/screenshots/liquid-glass/after-main-light.png) | ![Settings light](docs/screenshots/liquid-glass/after-settings-light.png) |

## Supported formats

| Kind | Extensions |
| --- | --- |
| ZIP archives | `.zip` (ZipCrypto and AES) |
| Microsoft Office | `.doc`, `.docx`, `.xls`, `.xlsx`, `.ppt`, `.pptx` |

RAR and 7z are **not** supported.

## Features

- Pattern (mask) and wordlist recovery with configurable worker count
- Session resume, optional audit logging, and completion notifications
- Light / dark / system theme and English / Russian / Hebrew (RTL)
- Desktop and Android from one shared codebase

## Stack

- Kotlin Multiplatform + Compose Multiplatform
- kotlinx.coroutines
- Zip4j (ZIP)
- Apache POI (Office)

## Build

**Prerequisites:** JDK 17, Android SDK for Android builds.

Desktop (run):

```bash
./gradlew run
```

Desktop packages (Windows MSI / Linux DEB; DMG target may exist in the Gradle config but is not part of the release matrix):

```bash
./gradlew packageReleaseDistributionForCurrentOS
```

Android debug install:

```bash
./gradlew installDebug
```

## Security & usage

Use this tool only to recover passwords for documents and archives **you own** or are explicitly authorized to access. Found passwords are shown in the UI so you can restore access; treat them as secrets.

## License

MIT — Copyright 2026 sudopydev

## Contributing

Issues and pull requests are welcome for bug fixes and improvements within the supported formats above.
