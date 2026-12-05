# Ta3ala Eshrab Shay — Architecture and implementation baseline

Project name: **Ta3alaEshrabShay** (تعالى اشرب شاي)

This document records product constraints, source-audited facts, and implementation decisions. It is a living engineering baseline, not a claim that planned features are already implemented.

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

The source audit confirms that this fork starts an embedded Neutrino instance through `io.element.neutrino.ble.startBle(...)`, initializes the BLE backend, exposes a snapshot of peers discovered over the BLE mesh, and configures a low-bandwidth CoAP/UDP federation sidecar. The Kotlin service comments describe the peer path as BLE/LAN via iroh. This is not evidence that arbitrary devices on the public internet can connect directly across CGNAT. Test the actual path on physical devices and inspect packet captures before making reachability claims. No hosted TURN/SFU/relay fallback is permitted.\n\nUpstream Neutrino's own README explicitly warns that it is experimental and not secure for untrusted/public networks, does not interoperate with normal Matrix yet, and lacks E2EE and file transfer. The current integration sets `trustedNetwork = false`; this is not a substitute for a security review or a complete peer authentication/E2EE design. Do not use it for sensitive real-world communication until the security gaps are resolved.

## Repository reality at project start

The upstream fork is an Android application:
- Kotlin + Jetpack Compose UI.
- Matrix Rust SDK integration.
- Android-specific Neutrino service modules under `services/neutrino`, including BLE initialization, peer snapshots, federation capture, and the CoAP/UDP sidecar configuration.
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
   - Define and implement authenticated peer identity, a reviewed secure handshake, encryption in transit, replay protection, and local key protection before claiming E2EE. Neutrino's current upstream state does not provide this.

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
- Test BLE discovery, same-LAN, Wi-Fi-to-mobile, mobile-to-mobile and CGNAT scenarios. Record which transport actually carries each packet; do not infer direct connectivity from a peer appearing in the discovery list.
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


## Blocking source-audit finding (2026-12-05)

The inherited transport is **not yet proven to satisfy the direct-only requirement**. The source currently contains an explicit comment in `services/neutrino/impl/.../NeutrinoNetwork.kt` stating that peers are reached over a `relay tunnel (BLE/LAN via iroh)`. The `DefaultNeutrinoService` starts the native BLE backend with `startBle(...)` and configures the low-bandwidth federation sidecar. A BLE peer-discovery result is not proof that application payloads use a direct peer-to-peer path, and the term “relay tunnel” is a red flag against the product's no-relay constraint.

**Do not ship or describe this transport as compliant with the no-relay requirement until its native iroh/BLE implementation and packet captures establish the actual route.** The next implementation gate is to trace the native transport dependency and determine whether the relay is a hosted third-party relay, a peer-operated forwarding hop, or merely a code comment describing a local transport abstraction. If it is a hosted relay, replace/disable that path; do not silently fall back to it. A direct-only connection may fail for peers behind incompatible NAT/CGNAT, and the UI must report that failure.

### Scope boundary for the current branch

No P2P file-transfer protocol, authenticated peer handshake, production E2EE, multi-party voice transport, Windows client, or complete product UI has been implemented by the documentation commits. The repository still inherits the upstream Element X Android app. The work must be added as tested code in subsequent commits; this document is not evidence of feature completion.
