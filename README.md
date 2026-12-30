<div align="center">

<img src="dist45/arc.webp" alt="RIFTRUSH V45 — Android multiplayer" width="100%">

# RIFTRUSH V45

Boot-powered flight in 10 side-view arenas. Play offline, host a hotspot match or share a six-digit PIN online.

[![Version](https://img.shields.io/badge/VERSION-V45-20b8d8?style=flat-square)](https://github.com/rishav-84ya/rift-rush-skybound-v45)
[![Android](https://img.shields.io/badge/PLATFORM-Android-34a853?style=flat-square&logo=android&logoColor=white)](#get-the-game)
[![Multiplayer](https://img.shields.io/badge/ONLINE-up%20to%208%20players-2563eb?style=flat-square)](#play-with-friends)
[![Protocol](https://img.shields.io/badge/PROTOCOL-41-7756cb?style=flat-square)](#multiplayer-architecture)
[![V45 verification](https://github.com/rishav-84ya/rift-rush-skybound-v45/actions/workflows/verify-v45.yml/badge.svg?branch=main)](https://github.com/rishav-84ya/rift-rush-skybound-v45/actions/workflows/verify-v45.yml)

[**Download page**](https://rift-rush-skybound-v45.officialtips527.workers.dev/) · [**How to play**](#play-with-friends) · [**Run a server**](#run-your-own-server) · [**Report an issue**](https://github.com/rishav-84ya/rift-rush-skybound-v45/issues)

Made by [**Rishav Chaurasiya**](https://github.com/rishav-84ya)

</div>

---

## Arc · 45.0.0009

[**Download the Android APK**](https://rift-rush-skybound-v45.officialtips527.workers.dev/download) · [**Scan the QR**](https://rift-rush-skybound-v45.officialtips527.workers.dev/qr.svg) · [**Check server status**](https://rift-rush-skybound-v45.officialtips527.workers.dev/v41/health)

| Armory | In the arena |
| :--- | :--- |
| ![Raijin with its Ember finish](docs/armory.webp) | ![Twin-stick combat in Prism Mine](docs/arena.webp) |
| Pick a primary and a secondary. Tap the spare to switch. Only the weapon in your hands spends ammo. | Watch the vent countdown. Avoid fire, move out of rockfall zones and use springs to restore health. |

### Flight and fire

Drag the lobby fighter to turn the 3D model. The active EVO weapon sets the armor color. In battle, the pilot moves on a 2D plane with a single flat weapon. Thrust comes from both boots. Release the movement stick to coast briefly, then fall.

Nudge the right stick to fire. The default trigger is 16% of the stick radius. In **Settings**, adjust **Touch fire** from 10% to 100%. Shots stop at cover.

| Pistol | Shotgun | SMG | Heavy | Rifle | Sniper |
| ---: | ---: | ---: | ---: | ---: | ---: |
| 565 | 465 | 640 | 875 | 900 | 1,400 |

Distances are maximum projectile paths in game units. Curved paths and obstacles reduce horizontal reach.

### Ten arenas

High Citadel · Ochre Pass · Blue Rift · Ember Keep · Dry Dock · Canopy · Prism Mine · Pulse Core · Shipgrave · Nightline

- **Raijin** pairs a 34-round magazine with a steady rifle cadence.
- **Mistral** trades damage per shot for a faster rate of fire.
- **Longbow** carries six high-speed rounds for precision shots.
- **Ragnarok** holds 90 rounds for sustained fire.

Choose a finish in **Armory → Weapons**. The four new families each offer a standard version and three EVO options. The full roster contains 28 families and 160 weapon configurations.

### Install the same build on both phones

This Android test build uses a separate package and test certificate. Older installs and their saves remain separate. Check **Settings → Help → Privacy & support** for the build number. Online rooms use `?nova=9` and a separate namespace. The server health response includes `"arc":9`. Legacy versions retain their original rooms.

<details>
<summary>Verify the APK and simulation</summary>

SHA-256 of the 3,368,145-byte APK

```
8f6ccdae5b2a3d570130d1b8c6acd60944b687d50378a36b4466f6e04f6bbed8
```

Run `node arc/verify.mjs` to check the arenas, EVO fuel recovery and single-weapon firing. Run `node arc/flight.mjs` for the physics and alignment checks. Run `node storm/download.mjs` to verify the packaged APK and attachment headers.

</details>

## The game

Fast-paced, side-view arena combat with solo and team matches, aerial movement, weapons, cover and a six-digit room PIN to play with friends.

| Solo arena | Team battles | Online rooms | Local play |
| :--- | :--- | :--- | :--- |
| Free-for-all against other players. | Join teams of up to 4 vs 4. | Create a room and invite friends over the internet. | The original Android game also includes LAN/hotspot and offline play. |

| Online capacity | Simulation target | Transport | Current build |
| :---: | :---: | :---: | :---: |
| **8 players** | **30 ticks/s** | **Binary WebSocket** | **V45** |

> **Project scope:** This repository contains the multiplayer server, shared simulation, client transport integration and download landing page. It is not the complete Android app source. The original game simulation retains its existing player-leaver takeover behavior; external LLM/agent integration is not required.

## Get the game

Choose [Get the APK](https://rift-rush-skybound-v45.officialtips527.workers.dev/download) on the download page or scan its QR code. The Worker returns the Android file directly. No GitHub account is needed.

## Play with friends

| 1. Install | 2. Host | 3. Join |
| :--- | :--- | :--- |
| Install a compatible V45 Android build on each phone. | Choose online multiplayer, create a room and share the six-digit PIN. | Select the same game server, enter the PIN and join the match. |

**Over the internet:** Friends in different cities or countries can join the same room when their compatible clients can reach the same online game server. The route and internet connection determine latency.

**LAN / hotspot:** The original Android game supports local play. Connect both phones to the same Wi-Fi network or hotspot and use the local multiplayer option. The internet game server is not needed for this path.

## Multiplayer architecture

The online server owns match state, physics and multiplayer synchronization. Clients send inputs and receive match snapshots using protocol 41 with MessagePack serialization.

```mermaid
flowchart LR
    A["Android player A"] <-->|"Inputs / snapshots"| S["Game server"]
    B["Android player B"] <-->|"Inputs / snapshots"| S
    C["Other players"] <-->|"Inputs / snapshots"| S
    S --> M["Authoritative match simulation"]
    M --> R["Room PIN · seats · reconnects"]
```

Choose **one** hosting path per room:

| Hosting option | Runtime | Purpose |
| :--- | :--- | :--- |
| Cloudflare Worker | Worker + `MATCHES41` Durable Object | Optional hosted multiplayer and APK landing page. |
| Self-hosted server | Node.js 22+ and `ws` | Independent multiplayer deployment on a reachable VPS or machine. |

The two hosting paths do not share match state. GitHub stores the code but does not itself host a continuously running game server.

## Run your own server

For the current Android app use the Cloudflare deployment below. The root Node server runs the classic simulation. Custom hosts require a compatible client configuration.

### Requirements

- Node.js 22 or newer
- npm
- A reachable host and valid TLS configuration for internet multiplayer

```bash
git clone https://github.com/rishav-84ya/rift-rush-skybound-v45.git
cd rift-rush-skybound-v45
npm install
npm test
npm start
```

Local server health: [http://127.0.0.1:8741/v41/health](http://127.0.0.1:8741/v41/health)  
WebSocket room path: `/v41/room/123456` (replace the digits with your actual room PIN).

<details>
<summary><b>Expose the Node.js server securely over the internet</b></summary>

Run the server on a VPS, dedicated server, or a reachable home machine. Choose a location near the players and configure your firewall/router and TLS.

```bash
HOST=0.0.0.0 PORT=8741 \
TLS_CERT=/path/to/fullchain.pem \
TLS_KEY=/path/to/privkey.pem npm start
```

Use an endpoint like `https://your-server.example:8741`. Alternatively use a TLS reverse proxy on port 443 that supports persistent WebSocket upgrades; restrict direct backend access when using a proxy.

Default process limits are 64 rooms and 256 open connections, configurable through `MAX_ROOMS` and `MAX_PEERS`. Matches live in memory and disappear if the process restarts. A six-digit PIN is not a strong password; monitor load and restrict access for private play.

</details>

<details>
<summary><b>Optional Cloudflare deployment and download website</b></summary>

```bash
npm install
npm run check   # bundle validation, no deployment
npm run deploy  # deploy the configured Worker
```

| Route / binding | Role |
| :--- | :--- |
| `/` | Game showcase, download and developer contact |
| `/download` | Direct Android attachment |
| `/qr.svg` | QR code pointing at the download route |
| `/v41/health` | Multiplayer health endpoint |
| `/v41/room/<six-digit-pin>` | Multiplayer WebSocket room |
| `MATCHES41` | Durable Object binding for game rooms |

The Worker reads `dist45/RIFTRUSH-V45.apk` through the `ASSETS` binding. Deploy the asset directory together with the Worker and update the expected digest in `storm/download.mjs` for every new APK. The QR code points to the stable download path.

</details>

<details>
<summary><b>Configure or rebuild Android clients for a new server</b></summary>

The repository is not the full Android source. Obtain the earlier full V45 source from your saved archive or repository history; the `rollback-before-ai-v2` baseline is the earlier human-game version.

```bash
node client/apply.mjs /path/to/full-v45-source
```

This script installs the configurable transport, updates the address field and invitations, removes the old STUN endpoint, and updates privacy text. Apply it to the matching source version, then build and sign the APK with your existing signing key and full project's build instructions. Both clients need compatible builds.

On each phone, open **Multiplayer → Multiplayer server → Change address** and enter the same HTTPS server URL. Existing APKs targeting the original Cloudflare V45 endpoint may still work with that endpoint while the Worker is running; using a different self-hosted endpoint requires a compatible client update. The integration leaves the original local LAN/hotspot path unchanged.

</details>

## Repository structure

```text
rift-rush-skybound-v45/
├── .github/workflows/   Automated multiplayer & Worker checks
├── client/              Integration for the full Android source
├── codec/               MessagePack codec license
├── docs/                Project artwork
├── server/              Online room and match simulation
├── tests/               Protocol, physics and network checks
├── web/                 Shared engine, wire format and transport
├── arc/                 Arc simulation, physics and single-weapon checks
├── storm/               Storm Foundry simulation and checks
├── dist45/              Android package and site image
├── worker.js            Cloudflare web and multiplayer entry point
├── wrangler.toml        Cloudflare binding configuration
└── package.json         Node dependencies and scripts
```

## Next milestones

- [x] Serve the test APK directly with an integrity check in CI.
- [ ] Sign the production build with a persistent Android release key.
- [ ] Connect the approved custom domain to the existing Worker.
- [ ] Test online matches between remote devices and hotspot/LAN matches on physical phones.

## Quality checks

| Command | What it checks |
| :--- | :--- |
| `npm test` | Room capacity, binary codec, match simulation, weapon behavior, physics and local WebSocket connectivity. |
| `npm run check` | Cloudflare Worker bundling without deployment. |
| [GitHub Actions](https://github.com/rishav-84ya/rift-rush-skybound-v45/actions) | Automated verification on main pushes and pull requests. |

Device installation, real internet RTT, hotspot behavior and long-running production load require separate device/network testing. The simulation targets 30 server ticks per second; device frame rates vary. Zero internet latency is not possible.

---

<div align="center">

### Built for the squad. Maintained by Rishav.

[GitHub profile](https://github.com/rishav-84ya) · [Game website](https://rift-rush-skybound-v45.officialtips527.workers.dev/) · [Feedback & bug reports](https://github.com/rishav-84ya/rift-rush-skybound-v45/issues)

</div>
