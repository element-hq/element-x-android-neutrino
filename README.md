# تعالى اشرب شاي | Ta3ala Eshrab Shay

**An Arabic-first community chat app built on Matrix and the Element X Android (Neutrino) codebase.**

Ta3ala Eshrab Shay is a customized Android client based on [Element X Android](https://github.com/element-hq/element-x-android). The project retains the upstream Kotlin, Jetpack Compose, Matrix Rust SDK, and Appyx foundations while introducing its own Egyptian-inspired visual identity.

> **Project status:** This repository currently includes a branding and Android app-icon asset update. A complete redesign of chat, room, member, and voice-channel screens is still separate work and should not be considered complete yet.

## Visual identity

The current identity is based on the supplied orange artwork and blue ornamental sign:

- **Primary orange:** `#FF6900`
- **Brand motif:** Egyptian tea gathering, hospitality, and conversation
- **Logo assets:** updated app logo, onboarding artwork, and launcher icon resources
- **Android launcher:** density-specific icons, round icons, monochrome icons, and adaptive icon backgrounds

The branding update is documented in [BRANDING_UPDATE_V2_AR.md](BRANDING_UPDATE_V2_AR.md).

## Technology

- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Messaging protocol:** Matrix
- **SDK:** Matrix Rust SDK through its Android FFI layer
- **Navigation:** Appyx
- **Minimum Android version:** Android 7.0 (API 24), inherited from the upstream project

## Build

1. Clone this repository.
2. Open the project in Android Studio.
3. Select the `app` run/build configuration.
4. Allow Gradle to sync, then build the required app variant.

For local Matrix Rust SDK development, see the upstream-derived [developer onboarding guide](docs/_developer_onboarding.md).

## Upstream project

This project is derived from [Element X Android](https://github.com/element-hq/element-x-android). The upstream architecture and applicable notices are retained. Please review the repository's [LICENSE](LICENSE) and [LICENSE-COMMERCIAL](LICENSE-COMMERCIAL) files before redistributing or using the code.

## Current branding scope

The current branding package updates the logo artwork, onboarding logo resources, Android launcher icon assets, and splash-screen colors. It does **not** claim that every Compose screen has already been re-themed. A full design-system and screen-level refresh requires its own implementation and UI verification.

## Copyright and license

Copyright notices and licensing terms from the upstream Element X Android project remain applicable. See [LICENSE](LICENSE) and [LICENSE-COMMERCIAL](LICENSE-COMMERCIAL) for the complete terms.
