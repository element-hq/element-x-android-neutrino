# Ta3ala Eshrab Shay — Architecture and implementation baseline

Project name: **Ta3alaEshrabShay** (تعالى اشرب شاي)

This document records the product constraints and the first implementation decisions for this fork.

## Non-negotiable product constraints

- No centralized homeserver, media server, SFU, TURN relay, cloud file storage, or hosted signaling service.
- Device-to-device communication must use direct peer connections. If a network topology cannot establish a direct path, report that the peer is unreachable; do not silently relay traffic.
- User files remain on the user's devices. No automatic cloud upload.
- File transfer must be resumable after app restart or network interruption.
- Target voice rooms: 5–10 participants, with everyone allowed to speak.
- 64 kbit/s is a low-bandwidth target to measure, not a guaranteed quality promise. The app must expose degraded-network status and adapt bitrate.
- Android and Windows are target platforms.
- Egyptian Arabic visual identity and the supplied React starter design are the UI reference.

## Important protocol constraint

Matrix's conventional Client-Server model assumes a homeserver. This project is based on the Element X Android Neutrino experimental fork because it contains a Neutrino networking service. We must not describe conventional Matrix federation/client-server behavior as serverless. Any feature that requires a central Matrix homeserver or a relay is out of scope unless the product owner explicitly changes this constraint.

The existing Neutrino integration must be audited before relying on it for internet-wide direct connectivity. LAN/Bluetooth peer discovery does not by itself prove that two arbitrary devices behind carrier-grade NAT can connect over the public internet. No TURN/SFU/relay fallback is permitted. Direct-connect limitations must be visible to users.

## Repository reality at project start

The upstream fork is an Android application:
- Kotlin + Jetpack Compose UI.
- Matrix Rust SDK integration.
- Android-specific Neutrino service modules under `services/neutrino`.
- Android Gradle build.
- The current repository is not a C++/Qt application and does not currently provide a Windows desktop client.

Do not rewrite the entire app in C++ as the first step. Preserve the working Android base while isolating networking/media/file-transfer interfaces. Evaluate a shared C++ core only for components where it provides measurable cross-platform value. A Windows client is a separate deliverable and requires a deliberate UI/platform strategy.

## Proposed component boundaries

1. **App/UI**
   - Keep the existing Android UI while the network prototype is validated.
   - Apply the Egyptian visual identity in a separate UI workstream.
   - Design shared product flows so a future Windows client can implement them.

2. **Peer connectivity**
   - Audit and test the existing Neutrino service and its discovery/transport behavior.
   - Direct connections only; no relay fallback.
   - Separate discovery, authenticated peer handshake, transport, and reconnect state.
   - Treat NAT traversal as an explicit capability test, not an assumed feature.

3. **Voice**
   - Evaluate direct peer audio using Opus.
   - Measure uplink/downlink, packet loss, jitter, latency, CPU and battery at 2, 5, 8 and 10 participants.
   - Full-mesh uplink grows with participant count and is unlikely to satisfy 10-way simultaneous speech at 64 kbit/s. Do not claim that target until measured.
   - Any distributed mixing design must be prototyped and threat/performance reviewed; no participant should become an undisclosed relay.

4. **Local files and transfer**
   - Store files in app-private local storage by default.
   - Use chunked transfer, per-chunk hashes, a durable transfer manifest, retry and resume.
   - Use lossless compression (for example Zstandard) only when it reduces size; already-compressed media may not shrink.
   - Preserve the original file unless the user explicitly chooses a compressed copy. Never promise that compression always saves space.
   - Encrypt data in transit and protect local metadata/keys.

5. **Room media player**
   - Local playback is local and does not consume network bandwidth.
   - Synchronized playback exchanges small control messages and requires each participant to have the media locally.
   - P2P streaming is a separate feature and must not be represented as local playback.

## First implementation milestones

### M0 — Repository and build audit
- Record current branch, upstream base, build variants, SDK/toolchain requirements and existing Neutrino modules.
- Build the unmodified Android app before making functional changes.
- Identify license obligations and preserve upstream notices.

### M1 — Direct-peer proof of concept
- Trace Neutrino discovery and transport code.
- Add instrumentation for peer discovery, handshake, direct path, reconnect and failure reasons.
- Test same-LAN, Wi-Fi-to-mobile, mobile-to-mobile and CGNAT scenarios.
- Verify with packet captures/logging that no relay or central media path is used.

### M2 — Resumable local file transfer
- Implement a local transfer manifest and chunk protocol.
- Test process kill, device restart, network loss, duplicate chunks and corrupted chunks.
- Benchmark compression on text, documents, images, audio and video.

### M3 — Voice feasibility
- Start with two peers, then test 5, 8 and 10 peers.
- Measure the 64 kbit/s scenario in both directions.
- Reject any topology that cannot meet the bandwidth target without a relay; document the actual supported participant/network envelope.

### M4 — Product UI and desktop strategy
- Port the supplied Egyptian design language into the Android app.
- Define Windows architecture after the peer-core interfaces are stable.
- Do not claim Android/Windows parity until both builds and device tests pass.

## Definition of done for the first P2P milestone

- Two devices establish a verifiably direct connection on a supported network.
- No TURN, SFU, server relay or cloud storage is contacted.
- A forced disconnect is reported clearly and does not trigger hidden relaying.
- Logs identify discovery, handshake, direct transport, reconnect and failure state.
