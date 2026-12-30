<div align="center">

<img width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:000000,100:087F35&height=220&section=header&text=RIFT%20RUSH%20V45&fontSize=38&fontColor=FFFFFF&animation=fadeIn" alt="RIFT RUSH V45"/>

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&size=19&pause=1000&color=39FF88&center=true&vCenter=true&width=650&lines=Android;Multiplayer;Game%20website" alt="Android | Multiplayer | Game website"/>

| **Android** | **Multiplayer** | **Game website** |
| :---: | :---: | :---: |
| ![Project](https://img.shields.io/badge/PROJECT-000000?style=for-the-badge&labelColor=087F35) | ![Code](https://img.shields.io/badge/SOURCE-000000?style=for-the-badge&logo=github) | ![Lab](https://img.shields.io/badge/RISHAV-LAB-087F35?style=for-the-badge) |

</div>

---

<div align="center">

<img src="docs/readme-banner.svg" width="100%" alt="RIFTRUSH V45 — Pixel World">

[![Download APK](https://img.shields.io/badge/DOWNLOAD-ANDROID_APK-39E6A5?style=for-the-badge&logo=android&logoColor=black)](https://rift-rush-skybound-v45.officialtips527.workers.dev/download)
[![Website](https://img.shields.io/badge/EXPLORE-GAME_SITE-38BDF8?style=for-the-badge&logo=cloudflare)](https://rift-rush-skybound-v45.officialtips527.workers.dev/)
[![Server health](https://img.shields.io/badge/SERVER-HEALTH-8B5CF6?style=for-the-badge)](https://rift-rush-skybound-v45.officialtips527.workers.dev/v41/health)
[![QR](https://img.shields.io/badge/SCAN-QR_CODE-F59E0B?style=for-the-badge)](https://rift-rush-skybound-v45.officialtips527.workers.dev/qr.svg)

**PIXEL WORLD / NATIVE ANDROID / VERSION 45.0.0018**


[Gameplay](#-combat-showcase) · [Arenas](#-arena-atlas) · [Loadouts](#-pick-a-loadout) · [Multiplayer](#-play-with-friends) · [Build](#-build-and-verify)

<img src="dist45/league.webp" width="100%" alt="Pixel World home screen">

</div>

## ⚡ Game features

| 🎮 COMBAT | 🌐 MULTIPLAYER |
| :--- | :--- |
| **Eight practice modes** — Free for All, Team Battle, Gun Ladder, Duel, Zombie, Snipers, Shotguns and Jet Arena. | **Online + Hotspot** — private rooms for 2–8 players. |
| **360° aiming** — twin-stick movement, jet flight and crouching. | **Six-digit PIN** — invite friends into a private match. |
| **52 weapons** — primary and spare slots, Standard and EVO I–III. | **Custom rules** — choose match duration, teams and room options. |
| **Twelve heroes** — unique skills and customizable outfits. | **Native Kotlin** — Android 8.0+, 30/60 FPS targets. |

> [!TIP]
> Download the test APK, select Practice to learn the controls, then host a room with friends.

## Pixel World controls

Green marks you and allies. Red marks opponents. Scarf, boots and tracers follow your weapon. Tap **Guns** to inspect the loadout, **Reload** to refill the held weapon and **Switch** to equip the spare. The roster lists one automatic perk and one power per hero. Tap the power above Fire. It recharges in 12 seconds, including time spent respawning.

Koi disappears from enemy views, radar and bot targeting for five seconds. Shots remain visible and can still hit Koi. The host simulates combat and clients receive game state, so this is a gameplay effect for trusted matches.

## 🎬 Combat showcase
 
<p align="center"><img src="docs/play.webp" width="768" alt="Practice footage with jumping, crouching and shooting"><br><em>Scripted Practice run rendered with the Kotlin desktop preview.</em></p>

Every round runs for **3, 5 or 10 minutes**. Highest elimination count wins. Equal scores draw. Try Jet Arena for unlimited fuel and ammo or practice with locked sniper and shotgun kits. Duel fixes the opponent count at one. In Zombie, watch for a red warning before each burst. Zombies must face you from the front with a clear line of sight before firing. Contact alone causes no damage.

**Edit Hero** saves a separate outfit for each hero. In EVO Armory, cycle Standard and EVO I–III above the preview. The selected tier applies across weapons.

**Edit Controls** on the pause screen lets you drag a control, resize it, change its panel opacity or hide it. Cycle through the labels to recover hidden controls. Only the host can extend a multiplayer timer.

| Training | Room rules |
| --- | --- |
| ![Practice](docs/practice.webp) | ![Rules](docs/rules.webp) |

Look for **ALLY** and **FOE** tags in team matches. Tap the timer to compare individual kills and deaths. Pulling the move stick down descends through ledges. **Kneel** keeps you on the platform. Near a floating weapon, tap **Take** to equip it. Your scarf and shots follow its color. Find Emote under Guns. Settings offers three control heights and three camera scales.

## 🗺️ Arena atlas

<img src="docs/arena.webp" width="100%" alt="The eight gameplay arenas rendered from the shared Kotlin draw code">

| Arena | What to watch |
| --- | --- |
| Skybreak | Jet vents launch fighters above the bridges. |
| Cinder Rift | Warning strips turn red before lava erupts. |
| Vinefall | Spore columns interrupt the waterfall ledges. |
| Night Market | Electric gates pulse between neon towers. |
| Whiteout | Ice slows braking. Shards descend over marked platforms. |
| Clockwork | Moving saws patrol the bridges. |

Sunken Spire and Eclipse remix existing scenery with new platform layouts.

The bright platform edges mark the collision surfaces. Fly through them from below or pull down to descend. Shots stop at the platforms. Background scenery stays outside the collision geometry.

## 🛡️ Pick a loadout
 
Use **Pin to top** to keep favorite guns on the first pages. Open **Guns** during a match to see ammunition, reload, take a nearby weapon or switch slots. Practice pauses while the bag is open. Online matches continue.

![In-match weapon inventory](docs/bag.webp)
 
![Hero Lab](docs/studio.webp)

| Heroes | Armory |
| --- | --- |
| ![Twelve selectable miniature heroes](docs/heroes.webp) | ![Primary and spare selection](docs/armory.webp) |
| Lynx dashes, Atlas shields, Wraith heals, Solar boosts fire rate, Zephyr refuels and Onyx rearms. | Choose two of 52 guns. Fire one at a time. Swapping preserves the spare magazine. |

- **Left stick** runs and flies. Use Kneel to lower your profile without dropping to the next platform.
- **Right stick** aims in any direction and fires. Settings offers 9%, 16% and 30% activation thresholds.
- **Bottom row** reloads or switches guns. Frag sits under Fire. The hero button triggers a skill with a 12-second cooldown.
- **Clock** opens the standings. Practice pauses. Multiplayer continues while the panel is open.

## 🌐 Play with friends

Install **45.0.0018** on each Android 8.0 or newer phone. This build targets 30 or 60 frames per second and schedules redraws before the Android draw pass. It updates RiftWorld 4517 (`app.riftrush.pixelworld`) and installs alongside Jet League and Pixel Preview.

1. Open Multiplayer and pick **Online** or **Hotspot** on all phones.
2. The host selects the map, mode, time and room rules, then chooses **Host room**.
3. Online guests select **Join room** and enter the six-digit PIN. Hotspot guests connect to the same local network, then enter the host's local IPv4 address and PIN. The network must allow devices to reach one another.
4. Tap a roster row as host to change sides in a team room. The host starts the match once everyone has joined. Keep the host phone in the foreground. Closing the host ends the room.

The host phone runs the simulation in both modes. Cloudflare relays binary messages for online matches at `/v41/room/<pin>?nova=18`. Local play uses TCP port 45818 and requires no internet server. Private matches assume a trusted host. The PIN is a short invitation code. Use a trusted local network for plaintext hotspot traffic.

## 🛠️ Build and verify

[Android project](league/) · [Kotlin simulation](league/src/Arena.kt) · [Drawing and animation](league/src/Art.kt) · [Network transport](league/src/Link.kt) · [Relay](server/Relay.js)

On Linux x86-64 use a Java 21 runtime with keytool, bash, curl, unzip, zip and OpenSSL. The setup script extracts the released art, fonts and effects from the APK and downloads Android build tools, the platform SDK and Kotlin dependencies. Keep the signing files private.

```sh
cd league
bash setup.sh
bash check.sh
bash verify.sh
bash preview.sh
bash build.sh
```

For an optional silent gameplay clip, install FFmpeg and run `bash preview.sh reel`. To exercise the production relay with two JVM clients, run `bash online-check.sh`. The check creates a temporary room, verifies movement, firing and crouching, then leaves.

The signed output is `league/out/RIFTRUSH-V45.apk`. A new checkout generates its own test key. A locally rebuilt APK cannot update a differently signed installation. Use a persistent release key for distribution.

The JVM checks exercise 133 platform landings, 18,772 aim poses, 64 eight-player simulations, touch controls, abilities and a two-client TCP loopback match. The previews use the game's draw calls with a desktop graphics adapter. Physical device performance and mobile network conditions require separate testing.

For the Worker use Node.js 22 or newer at the repository root.

```sh
npm install
npm test
npm run check
```

The Worker serves the direct download from `dist45/RIFTRUSH-V45.apk`. Update the digest in `storm/download.mjs` whenever the APK changes. The older server namespaces remain available for previous builds.

Released test APK, 4228362 bytes. SHA-256

```text
e1de8884ea5cb2c323170ebae7307c46969f4df4c8acddce53970e67697d5958
```

Barlow Condensed is covered by the [SIL Open Font License](league/assets/OFL.txt). Kotlin, OkHttp and Okio use the [Apache License 2.0](league/Apache-2.0.txt).


---

<div align="center">

**Designed and developed by [Rishav Chaurasiya](https://github.com/rishav-84ya)**

</div>
