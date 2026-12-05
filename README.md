# تعالى اشرب شاي | Ta3ala Eshrab Shay

**A work-in-progress, direct-peer communications experiment for Android, with Windows planned.**

> **Status: experimental — not production-ready.** This repository currently starts from Element X Android Neutrino. It is not yet a finished independent messenger, does not yet provide verified end-to-end encryption for its P2P path, and does not yet contain a Windows client.

## Product direction

Ta3ala Eshrab Shay aims to make private communication work directly between users' devices, without operating a central messaging or media infrastructure.

The intended product includes:
- Direct peer-to-peer messaging and presence.
- Local-first file storage and resumable peer-to-peer file transfer.
- Multi-participant voice rooms, with low-bandwidth behavior measured rather than promised.
- A room media player for local playback, synchronized playback, and (as a separate mode) peer-to-peer streaming.
- An Egyptian Arabic visual identity.
- Android first; Windows is a planned platform, not an existing build.

## Non-negotiable networking policy

- No hosted homeserver, TURN server, SFU, media relay, cloud file storage, or hosted signaling service.
- No silent relay fallback. If a direct peer path cannot be established, the app must report that the peer is unreachable.
- Device-local data remains on the device unless the user explicitly sends it to another peer.
- Connectivity, security, and performance claims must be backed by reproducible tests.

**Important:** direct-only networking cannot guarantee connectivity between every pair of devices. Carrier-grade NAT, restrictive firewalls, unavailable discovery paths, and mobile OS background restrictions can prevent a direct connection. The app must explain these limits rather than route around them through a server.

## What the current foundation actually is

This repository is based on [Element X Android Neutrino](https://github.com/element-hq/element-x-android-neutrino):
- Android app written primarily in Kotlin and Jetpack Compose.
- Matrix Rust SDK integration.
- Embedded Neutrino component, with an Android BLE and iroh federation transport and a low-bandwidth CoAP/UDP sidecar in the current fork.
- The current code is **not** a C++/Qt application and does **not** include a Windows desktop client.

Neutrino is an experimental embedded Matrix homeserver, not a complete production messenger. Upstream explicitly documents that it is not secure for untrusted/public networks, does not interoperate with normal Matrix yet, and currently lacks end-to-end encryption and file transfer. Therefore, this repository must not be presented as secure or production-ready until those gaps are addressed and independently tested. See the [Neutrino upstream README](https://github.com/element-hq/neutrino).

## Current implementation status

| Area | Status |
|---|---|
| Android source foundation | Present (inherited from upstream) |
| Embedded Neutrino service | Present; experimental |
| BLE and iroh peer discovery and federation path | Present in inherited integration; needs controlled device-to-device validation |
| Public-internet direct connectivity across arbitrary NAT/CGNAT | Not proven |
| Authenticated peer identity and production E2EE | Not complete / not verified |
| Resumable P2P file transfer | Not implemented as a Ta3ala feature |
| 5–10 person simultaneous voice rooms | Not implemented/validated as a Ta3ala feature |
| 64 kbit/s voice target | Benchmark target only; no guarantee |
| Egyptian product UI | Planned |
| Windows client / EXE | Not present; planned |

## Engineering plan

1. **Audit and build:** establish a reproducible baseline, document dependencies and licenses, and build the unchanged Android app.
2. **Direct-peer proof:** validate peer discovery and direct transport on two physical devices; capture packet traces and prove that no prohibited relay is used.
3. **Security foundation:** define authenticated peer identity, key lifecycle, secure handshake, replay protection, and recovery before exposing real conversations to untrusted networks.
4. **Resumable files:** add chunked transfer, per-chunk integrity checks, durable checkpoints, retry, and restart recovery. Keep originals unless the user chooses otherwise.
5. **Voice feasibility:** benchmark Opus and network behavior with 2, 5, 8, and 10 participants. Treat 64 kbit/s as a test condition, not a product promise.
6. **Room media:** distinguish local playback, synchronized playback of files already present on each device, and P2P streaming from the file owner's device.
7. **Product UI and Windows:** apply the supplied Egyptian design direction and define a Windows client only after shared protocol boundaries are stable.

See [the architecture and milestone document](docs/TA3ALA_ARCHITECTURE.md).

## Build

The Android project can be opened in Android Studio. Select the `app` run configuration. Build prerequisites and dependency access follow the upstream project; some Neutrino artifacts are published through GitHub Packages and may require package-read credentials.

Typical commands:

```bash
./gradlew tasks
./gradlew assembleDebug
./gradlew test
```

A successful source checkout or Gradle configuration is not proof that all app variants build. Record the exact command, toolchain, commit, and result when reporting a build.

## Contributing and reporting

- Do not add TURN, SFU, hosted signaling, cloud storage, or hidden relay fallback.
- Do not claim E2EE, anonymity, direct internet reachability, resumable transfer, voice-room capacity, or Windows support without tests.
- Keep upstream copyright and license notices intact.
- Report device model, Android version, network type, app commit, logs, and packet-capture evidence with connectivity bugs.
- Never include passwords, access tokens, private keys, or message contents in logs or issue reports.

## License

This fork inherits licensing obligations from its upstream components. The Element X Android source states AGPL-3.0-or-later or a separate Element commercial license; Neutrino is AGPL-3.0-only. Review the repository's LICENSE files and each dependency's license before distributing binaries or modified source. This README is not legal advice.
