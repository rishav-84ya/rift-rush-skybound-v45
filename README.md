<div align="center">

<img src="dist45/league.webp" width="100%" alt="Jet League home screen with Kestrel above Skybreak">

# RIFTRUSH V45 · Jet League

**Native Android · Kotlin · 45.0.0013 · 2–8 players**

[Download page](https://rift-rush-skybound-v45.officialtips527.workers.dev/) · [Android test APK](https://rift-rush-skybound-v45.officialtips527.workers.dev/download) · [QR code](https://rift-rush-skybound-v45.officialtips527.workers.dev/qr.svg) · [Server health](https://rift-rush-skybound-v45.officialtips527.workers.dev/v41/health)

Created by [Rishav Chaurasiya](https://github.com/rishav-84ya)

</div>

## Take the high ground
 
<p align="center"><img src="docs/play.webp" width="768" alt="Practice footage with jumping, crouching and shooting"><br><em>Scripted Practice run rendered with the Kotlin desktop preview.</em></p>

Pick **Practice** for an offline match against one to seven opponents. Choose Easy, Pro or Expert and play solo or in teams. Tap the lime rule button to cycle modes and set the timer to 1, 3, 5 or 10 minutes. Multiplayer supports solo and team KO races.

| Practice rule | Objective |
| --- | --- |
| KO Race | Reach the selected elimination goal. |
| Timed Score | Finish with the most eliminations. |
| Gun Ladder | Each elimination advances your primary weapon. |
| One Life | Be the last fighter or team standing. |

Look for **ALLY** and **FOE** tags in team matches. Tap **Scores** to compare individual kills and deaths. **Drop** descends through ledges. **Crouch** keeps you on the platform. Near a floating weapon, tap **Take** to equip it. Your scarf and shots follow its color. **Emote** sends a smile. Settings offers three control heights and three camera scales.

<img src="docs/arena.webp" width="100%" alt="The six gameplay arenas rendered from the shared Kotlin draw code">

| Arena | What to watch |
| --- | --- |
| Skybreak | Jet vents launch fighters above the bridges. |
| Cinder Rift | Warning strips turn red before lava erupts. |
| Vinefall | Spore columns interrupt the waterfall ledges. |
| Night Market | Electric gates pulse between neon towers. |
| Whiteout | Ice slows braking. Shards descend over marked platforms. |
| Clockwork | Moving saws patrol the bridges. |

The bright platform edges mark the collision surfaces. Fly through them from below or pull down to descend. Shots stop at the platforms. Background scenery stays outside the collision geometry.

## Pick a loadout

| Heroes | Armory |
| --- | --- |
| ![Six selectable miniature heroes](docs/heroes.webp) | ![Primary and spare selection](docs/armory.webp) |
| Kestrel dashes, Vector shields, Spore heals, Quasar boosts fire rate, Glint refuels and Comet rearms. | Choose two of 32 guns. Fire one at a time. Swapping preserves the spare magazine. |

- **Left stick** runs and flies. Use Crouch to lower your profile without dropping to the next platform.
- **Right stick** aims in any direction and fires. Settings offers 9%, 16% and 30% activation thresholds.
- **Bottom row** throws a grenade, reloads the active weapon or swaps guns. The hero button triggers a skill with a 12-second cooldown.
- **Clock** opens the standings. Practice pauses. Multiplayer continues while the panel is open.

## Play with friends

Install **45.0.0013** on each Android 8.0 or newer phone. This build targets 30 or 60 frames per second and schedules redraws before the Android draw pass. It uses the same test signing certificate as 45.0.0011. The package uses `app.riftrush.league` and installs separately from earlier versions.

1. Open Multiplayer and pick **Online** or **Hotspot** on all phones.
2. The host selects the map, mode, goal and health, then chooses **Create room**.
3. Online guests select **Join room** and enter the six-digit PIN. Hotspot guests connect to the same local network, then enter the host's local IPv4 address and PIN. The network must allow devices to reach one another.
4. The host starts the match once everyone has joined. Keep the host phone in the foreground. Closing the host ends the room.

The host phone runs the simulation in both modes. Cloudflare relays binary messages for online matches at `/v41/room/<pin>?nova=13`. Local play uses TCP port 45813 and requires no internet server. Private matches assume a trusted host. The PIN is a short invitation code. Use a trusted local network for plaintext hotspot traffic.

## Build and verify

[Android project](league/) · [Kotlin simulation](league/src/Arena.kt) · [Drawing and animation](league/src/Art.kt) · [Network transport](league/src/Link.kt) · [Relay](server/Relay.js)

On Linux x86-64 use a Java 21 runtime with keytool, bash, curl, unzip, zip and OpenSSL. The setup script extracts the released art, fonts and effects from the APK and downloads Android build tools, the platform SDK and Kotlin dependencies. Keep the signing files private.

```sh
cd league
bash setup.sh
bash check.sh
bash preview.sh
bash build.sh
```

For an optional silent gameplay clip, install FFmpeg and run `bash preview.sh reel`. To exercise the production relay with two JVM clients, run `bash online-check.sh`. The check creates a temporary room, verifies movement, firing and crouching, then leaves.

The signed output is `league/out/RIFTRUSH-V45.apk`. A new checkout generates its own test key. A locally rebuilt APK cannot update a differently signed installation. Use a persistent release key for distribution.

The JVM checks exercise 105 platform landings, 11,552 aim poses, 48 eight-player simulations, touch controls, abilities and a two-client TCP loopback match. The previews use the game's draw calls with a desktop graphics adapter. Physical device performance and mobile network conditions require separate testing.

For the Worker use Node.js 22 or newer at the repository root.

```sh
npm install
npm test
npm run check
```

The Worker serves the direct download from `dist45/RIFTRUSH-V45.apk`. Update the digest in `storm/download.mjs` whenever the APK changes. The older server namespaces remain available for previous builds.

Released test APK, 4,195,464 bytes. SHA-256

```text
c06ad3ac66cb560b67c2e6b6b5bc38d1b11fc8ab9e3fda0ef150d1d2b8ffd7c6
```

Barlow Condensed is covered by the [SIL Open Font License](league/assets/OFL.txt). Kotlin, OkHttp and Okio use the [Apache License 2.0](league/Apache-2.0.txt).

