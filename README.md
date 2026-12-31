[![RIFTRUSH V45 Pixel World • Lynx in Night Market](docs/cover.png)](https://rift-rush-skybound-v45.officialtips527.workers.dev/)

<div align="center">

**ANDROID 8+　 /　 TEST BUILD 4518　 /　 4.23 MB**

[**▼ DOWNLOAD APK**](https://rift-rush-skybound-v45.officialtips527.workers.dev/download?build=4518)　 ·　 [**▶ WATCH 12s**](https://rift-rush-skybound-v45.officialtips527.workers.dev/#watch)　 ·　 [**♫ COMBAT AUDIO**](https://rift-rush-skybound-v45.officialtips527.workers.dev/pixel/combat.mp3)　 ·　 [**SCAN QR**](https://rift-rush-skybound-v45.officialtips527.workers.dev/qr.svg)

[Install](#install-on-android) · [Troubleshooting](#installation-help) · [Controls](#pixel-world-controls) · [Website](https://rift-rush-skybound-v45.officialtips527.workers.dev/)

</div>

![Pixel World gameplay, roster and outfit editor](docs/play.webp)

**RIFTRUSH V45** is a pixel arena shooter for Android by Rishav Chaurasiya. Fly over a lava vent, dodge across a rooftop or vanish as Koi. Train offline or host a timed match for 2–8 friends.

[Watch the MP4](https://rift-rush-skybound-v45.officialtips527.workers.dev/pixel/reel.mp4) or [play the sound effects](https://rift-rush-skybound-v45.officialtips527.workers.dev/pixel/combat.mp3). The 12-second clip uses the Kotlin game renderer with game sounds mixed in. There is no dialogue.

![Animated illustration of Pixel World](docs/project-motion.svg)

## Install on Android

1. [Download RIFTRUSH-V45.apk](https://rift-rush-skybound-v45.officialtips527.workers.dev/download?build=4518). Wait for the download to finish, then open **Files → Downloads** and tap the APK.
2. If Android asks, select **Settings → Allow from this source** only for the trusted browser or file manager you used. Return to the installer.
3. Choose **Install** or **Update**, then **Open**. This build updates RiftWorld 4517. Keep Play Protect on.
4. Search Settings for **Install unknown apps**, select that same app and turn the permission off again.
5. Select **Practice → Free for All → Start Practice**. For online matches, install 4518 on all phones.

## Installation help

<details><summary><b>Download incomplete or file will not open</b></summary>

Check free storage and your connection. Remove only the incomplete download. Download again and wait for 4,228,362 bytes. Open the APK from Files. A ZIP, HTML page or partial file cannot install.

</details>

<details><summary><b>Cancelling… or no installer appears</b></summary>

Open the completed APK from Files → Downloads. Check that Files is permitted to install unknown apps if you trust the source. Restart the phone and retry once. If cancellation continues, note the next message. Cancelling alone does not identify the cause.

</details>

<details><summary><b>App not installed or package conflicts</b></summary>

Check for a newer build or a differently signed copy. Try the matching update from the original developer. Keep your installed game until you have backed up your data. Uninstalling can erase progress and settings.

</details>

<details><summary><b>Invalid package or incompatible device</b></summary>

Confirm Android 8.0 or later. Compare the file size and SHA-256 with this page. If a fresh download still fails, send the exact error and phone model to the developer.

</details>

<details><summary><b>Play Protect or administrator blocked installation</b></summary>

Stop and keep security checks on. Ask the developer to verify the file or contact your device administrator. Do not bypass a security warning.

</details>

[Android installation guidance](https://support.google.com/pixelphone/answer/7391672) · [Report a problem](mailto:chaurasiyarishav39@gmail.com) with the Android version, phone model and exact message. Hide personal details in screenshots.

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

[Jersey 10](dist45/pixel/Jersey-OFL.txt) powers the website lettering. Barlow Condensed is covered by the [SIL Open Font License](league/assets/OFL.txt). Kotlin, OkHttp and Okio use the [Apache License 2.0](league/Apache-2.0.txt).


---

<div align="center">

**Designed and developed by [Rishav Chaurasiya](https://github.com/rishav-84ya)**

</div>

---

<p align="center">
  <a href="https://github.com/rishav-84ya"><img src="https://raw.githubusercontent.com/rishav-84ya/rishav-84ya/main/art/rishav.png" width="54" height="54" alt="Rishav Chaurasiya pixel portrait"></a><br>
  <strong>Rishav Chaurasiya</strong><br>
  <a href="https://github.com/rishav-84ya">GitHub profile · @rishav-84ya</a> &nbsp; · &nbsp; <a href="https://github.com/rishav-84ya/rift-rush-skybound-v45">Repository</a> &nbsp; · &nbsp; <a href="https://github.com/rishav-84ya?tab=repositories">All projects</a>
</p>
