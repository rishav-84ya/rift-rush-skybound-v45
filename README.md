<div align="center">

<img src="dist45/circuit.webp" alt="RIFTRUSH V45 — Android multiplayer" width="100%">

# RIFTRUSH V45

Fight through the 15-round Red Circuit. Train offline or invite friends to eight illustrated 2D arenas.

[![Version](https://img.shields.io/badge/VERSION-V45-20b8d8?style=flat-square)](https://github.com/rishav-84ya/rift-rush-skybound-v45)
[![Android](https://img.shields.io/badge/PLATFORM-Android-34a853?style=flat-square&logo=android&logoColor=white)](#get-the-game)
[![Multiplayer](https://img.shields.io/badge/ONLINE-up%20to%208%20players-2563eb?style=flat-square)](#play-with-friends)
[![Protocol](https://img.shields.io/badge/CIRCUIT-10-7756cb?style=flat-square)](#multiplayer-architecture)
[![V45 verification](https://github.com/rishav-84ya/rift-rush-skybound-v45/actions/workflows/verify-v45.yml/badge.svg?branch=main)](https://github.com/rishav-84ya/rift-rush-skybound-v45/actions/workflows/verify-v45.yml)

[**Download page**](https://rift-rush-skybound-v45.officialtips527.workers.dev/) · [**How to play**](#play-with-friends) · [**Run a server**](#run-your-own-server) · [**Report an issue**](https://github.com/rishav-84ya/rift-rush-skybound-v45/issues)

Made by [**Rishav Chaurasiya**](https://github.com/rishav-84ya)

</div>

---

## The Red Circuit · 45.0.0010

[**Download the Android test APK**](https://rift-rush-skybound-v45.officialtips527.workers.dev/download) · [**Scan the QR**](https://rift-rush-skybound-v45.officialtips527.workers.dev/qr.svg) · [**Check server status**](https://rift-rush-skybound-v45.officialtips527.workers.dev/v41/health)

Kiran vanished inside a rigged tournament. Enter as Rook, find the stolen ledger and fight your way to Marshal Ash.

| Armory | Glacier Run |
| --- | --- |
| ![Twelve guns and three finishes](docs/armory.webp) | ![The opening duel on an ice bridge](docs/arena.webp) |

### Story tournament

| Stage | Rounds | Challenge |
| --- | --- | --- |
| Open trials | 01–03 | Earn a pass, take the beacons and beat the Keeper. |
| Qualifiers | 04–06 | Cover an escape and trace the signal through the mines. |
| Quarterfinals | 07–09 | Outscore Vex and hunt the enforcer. |
| Semifinals | 10–12 | Hold the harbor and win the rematch. |
| Championship | 13–15 | Broadcast the ledger, break the guard line and face Ash. |

Wins unlock the next round. Progress and medals stay on this installation. Offline practice has its own rivals and leaves the story unchanged.

### Controls

- Drag the left stick sideways to run, up to fly or fully down to drop through a platform. Land to refill fuel faster.
- Aim around the right stick to fire. The initial threshold is 16% of the radius. Adjust it in Settings.
- Equip a primary and spare. Tap the spare to switch, the active magazine to reload or Frag to throw. Choose from twelve weapons and three finishes.
- Follow the lit edges for landings. Platforms stop shots. Background scenery is decorative.

**Arenas** · Glacier Run · Cinder Gate · Ironworks · Old Canopy · Prism Hollow · Pulse Station · Salt Wreck · Neon Meridian

## Get the game

Install build **45.0.0010** on every phone. This is a separately signed test app. Older builds keep their saves and use separate rooms.

<details>
<summary>Check the Android download</summary>

SHA-256 for 4,081,081 bytes

```text
fc339890ba49283662a5d0f2deb04ed1ded7a0fc93398d7e2ef77b2c2c543e0d
```

Run `node storm/download.mjs` for the digest and HTTP headers. Run `node circuit/test.mjs` for spawn heights, jet landings, tournament outcomes, weapons and room permissions.

</details>

## Play with friends

1. Open **Multiplayer** and select **Online** or **Hotspot**. Hotspot players must share a Wi-Fi network or phone hotspot.
2. The host chooses a map, mode and score limit, then taps **Create room**.
3. Friends select the same connection type and enter the six-digit PIN. The host taps **Start match**.

Rooms support 2–8 human players in solo or teams. Story and practice opponents are offline only.

## Multiplayer architecture

Online rooms use `/v41/room/<six-digit-pin>?nova=10`. A Cloudflare Durable Object runs the match at a target of 60 simulation steps and 30 JSON snapshots per second. A hotspot match uses the hosting phone. The room namespace keeps prior versions separate. Health responses include `circuit` and `circuitSettings` alongside the legacy fields.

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
├── circuit/             Current gameplay, private rooms and tests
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
