# Rift Rush Skybound V45 — Online multiplayer

A standalone, self-hosted server for human multiplayer in Rift Rush. The server uses the original V45 protocol 41, authoritative match simulation, binary MessagePack frames, room PINs, seat authentication, reconnects, and solo/team play for up to eight players per room. No external model API, agent gateway, hosted relay account or provider-specific runtime is required. The existing normal game simulation (including takeover after a player leaves) is retained.

## Run locally

Node.js 22 or newer is required. Install the WebSocket dependency and start:

```sh
npm install
npm test
npm start
```

Local endpoint: `http://127.0.0.1:8741/v41/health`. The game protocol accepts WebSocket upgrades at `/v41/room/123456` (replace with the room PIN).

## Play across the internet

GitHub stores code; it does not provide a continuously running WebSocket game server. Run this project on a reachable machine (a VPS, dedicated server, or a home machine with a reachable public address and appropriate firewall/router rules). Select a location close to the players. For public use, provide a valid TLS certificate and key for your own hostname and open the selected TCP port, or use a TLS reverse proxy that supports persistent WebSocket upgrades.

```sh
HOST=0.0.0.0 PORT=8741 TLS_CERT=/path/to/fullchain.pem TLS_KEY=/path/to/privkey.pem npm start
```

Once reachable, the endpoint is `https://your-server.example:8741`. A TLS reverse proxy on port 443 can instead forward to the local HTTP listener on 8741. Restrict direct backend access when using a proxy. Monitor load and restrict access if running for a private group. Default process limits are 64 rooms and 256 open connections, configurable via MAX_ROOMS and MAX_PEERS. Matches are in memory and are lost if the process restarts. A six-digit room code is not a password against determined guessing.

## Update the phone clients

The repository now contains multiplayer source only. The full Android/web application and old APKs remain accessible in Git history. Existing V45 APKs have the previous provider's URL restrictions and will not connect to this server unchanged.

1. Obtain the full earlier V45 source from your own saved archive or the prior commit in Git history (the **rollback-before-ai-v2** previous commit is the original human-game baseline).
2. From this repository run `node client/apply.mjs /path/to/full-v45-source`. This installs the configurable transport, updates the address field, shares the address with invitations, removes the old STUN endpoint and updates the privacy text.
3. Build and sign a new APK using the full project's build instructions and your signing key. Both phones need the updated build.
4. On each phone open Multiplayer → Multiplayer server → Change address. Enter the same HTTPS server URL and save. One friend creates a room, shares the PIN, and the others join. Local LAN/hotspot play is unchanged.

No public endpoint is provisioned by this repository. Without a running, reachable replacement server, internet multiplayer will be offline. Zero internet latency cannot be guaranteed; simulation targets 30 ticks/second, independent of the phones' rendering rate.

## Contents

- `server/`: portable WebSocket adapter and authoritative match logic.
- `web/`: shared multiplayer simulation, maps/weapons configuration, wire codec, and configurable client transport (not a complete web app).
- `client/`: integration script for the full phone client.
- `tests/`: room capacity, maps, weapon switching, input expiry, rejoin, codec, timing, and live local WebSocket tests.
- `codec/`: bundled codec license.

The server is intended for testing/private play. Device installation, public internet round-trip time, and sustained production load require separate verification.
