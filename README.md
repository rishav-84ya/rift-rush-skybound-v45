# Rift Rush · Skybound V45

Android test build for account-free play. Install Rift-Rush-Skybound-v45.apk on each phone. Package app.rift.skybound2 installs separately from V44. It starts a fresh save. Local profile, settings, presets and career are held in WebView local storage. There is no sign-in, Supabase, player database or GitHub lookup. Clearing storage or removing the app can erase progress. No cross-device restore or verified player identity.

## Play

- Open Practice offline or choose Multiplayer. For LAN, connect both phones to the same private hotspot. The creator runs the LAN game.
- Online players must use the same server. Create a room and share the six digits. The joiner enters the room code once. V45 pre-fills the last online code for ten minutes on that server. It can expire before then. A temporary seat token lets the original client recover short disconnects.
- The included APK defaults to the existing V44 preview for compatibility. TXT on the stats line means text. To test V45 after staging, open Multiplayer → Test server → Change address on every phone. Enter skybound-v45-preview.officialtips527.workers.dev only after verifying that deployment in the officialtips527 account. Save and reopen the room. BIN means binary frames were received. No game data is routed through GitHub.

## Implementation

The inherited Java Android WebView and hotspot bridge are compiled in android-shell.zip. The original Java sources were unavailable. build.py replaces assets, icon and manifest values and uses a new ephemeral key each run. Keep the included test build for matching signatures. Rebuilding without a matching key requires removing the old V45 test package first, which can lose data. Use a maintained native project and a stable signing key before release.

The 16 parallax backgrounds use a cached WebGL 2 texture with Canvas fallback on context loss, unsupported hardware or Eco mode. Foreground and HUD remain Canvas 2D. The small textures are generated from the packaged sheets to allow WebGL upload on file origins. Gameplay still runs during texture load.

One Durable Object owns each online room, including movement, collisions, weapons, AI, score and time. Simulation targets 30 ticks/s, with 120 Hz physics substeps. Each client predicts local movement, reconciles snapshots and interpolates other players. At six or more players the Worker alternates recipients for 15 snapshots/s per phone. MessagePack follows a text handshake on the existing v41 route. No player data is persisted by the Worker. SQLite-backed class registration is for Cloudflare provisioning only. In-memory rooms are lost on restart. Worker observability logs periodic aggregate counts. Client diagnostics remain local.

## Reproduce

Use Node 24, npm, Python 3 with cryptography, OpenSSL and a Chromium executable. Generated assets are checked in.

```sh
npm install
npm test
npm run check
bash local-test.sh node tests/bench41.mjs 4
TEAMS=1 bash local-test.sh node tests/bench41.mjs 8
TEXT45=1 bash local-test.sh node tests/bench41.mjs 4
bash local-test.sh node tests/controls-match41.mjs 2
node tests/physics45.mjs
# Set CHROMIUM to the local executable first
node verify45.cjs
SOFTWARE_GL=1 node verify45.cjs
node lan45.cjs
bash local-test.sh node chromium41.cjs
# Optional encrypted loopback benchmark in an isolated Python environment
python -m pip install aioquic==1.10.0 websockets==16.0
python tests/transport45.py
# Rebuild in a working copy, overwrites the test APK
python build.py
python verify.py
```

Regenerate web/binary.js with npm run codec and web/landscapes.js with node codec/landscapes.cjs. The Worker uses the checked-in JS modules directly. No automatic deployment workflow is included. Wrangler dry-run only checks the bundle. For authorized staging use a separate Worker named skybound-v45-preview with this wrangler.toml and a fresh namespace. Verify /v41/health reports build 45 and binary true before testing. Never point this configuration at the existing production Worker.

## Measurements

Local workerd and simulated clients ran on one machine. Each measured segment lasted about 16 seconds. Input-to-snapshot includes scheduling and excludes rendering. These results do not measure real internet RTT or phone FPS.

| Players | Mode | Ticks/s | Tick p95 ms | Input-to-snapshot p95 ms | Ticks over 50 ms |
|---|---|---:|---:|---:|---:|
| 2 | 1v1 | 29.51 | 36 | 41.68 | 7 |
| 4 | FFA | 29.70 | 36 | 46.90 | 5 |
| 8 | 4v4 | 29.00 | 37 | 77.08 | 9 |

All three reported zero request errors. Four-player payloads averaged roughly 44 kB/s per recipient versus 66 kB/s with text in separate runs. An experimental eight-player full-rate run (fast8.log) raised bandwidth to about 74 kB/s and p95 input delay to 103 ms, so that change was reverted. With injected jitter, two-player p95 input delay reached 193 ms. Stutters remain possible.

The JS world advance p95 was 1.09 ms per tick in a separate Node run without transport. No Rust/WASM port was justified by that measurement. The Python encrypted loopback echo test measured lower median times with WebSockets than QUIC datagrams. This comparison depends on the Python libraries and does not predict real mobile performance. QUIC is benchmark-only.

See results/ for measurements. Chromium tested simulated LAN using a mock native bridge, online reconnect and bot takeover. Software WebGL tested context loss. Scripted fullscreen calls can be denied without a gesture. Still required before shipping are multi-phone hotspot, cellular and real V45 edge tests, sustained thermal and frame pacing tests, native bridge review, abuse controls for public rooms and release signing.
