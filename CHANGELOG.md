# Changelog

All notable changes to Unlock Docs are listed here.

## 1.3.0 - 2026-12-15

### Added
- Liquid glass UI across main, settings, about, dialogs, inputs, and controls
- Shared design tokens for colors, spacing, type, and shapes

### Fixed
- ZIP ZipCrypto checks no longer accept wrong passwords about 1 in 256 times; entry CRC / AES MAC is verified
- Starting a new unlock no longer reuses the previous file’s cached handler state
- Progress counter no longer double-counts when a password is found
- Session resume uses a stable SHA-256 id (old hashCode sessions are ignored) and skips large offsets safely
- Audit log stores file names only, not full paths
- Android app backups disabled so session and audit data are not included in device backups

### Changed
- Android release APKs are R8-shrunk (smaller install size)
- Version aligned to 1.3.0 across the in-app About screen, Android, and desktop packages
- File picker no longer lists unimplemented RAR / 7z formats

## 1.2.0

- Release packaging targets Windows, Linux, and Android (macOS removed from the release matrix)
- Release workflow and signed APK build hardening

## 1.0.0

- Initial public release: Android APK plus desktop recovery for encrypted ZIP and Office files
- Pattern and wordlist modes, basic settings, and i18n
